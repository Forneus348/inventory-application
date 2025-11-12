package com.example.order_service.service;

import com.example.order_service.client.StockServiceClient;
import com.example.order_service.dto.StockItemRequest;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderItem;
import com.example.order_service.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final StockServiceClient stockServiceClient;

    public OrderService(OrderRepository orderRepository, StockServiceClient stockServiceClient) {
        this.orderRepository = orderRepository;
        this.stockServiceClient = stockServiceClient;
    }

    @Transactional
    public Order createOrder(OrderRequest orderRequest) {
        log.info("Creating order for user: {}", orderRequest.getUserId());
        List<Map<String, Object>> stockCheckRequests = orderRequest.getItems().stream()
                .map(item -> {
                    Map<String, Object> request = new HashMap<>();
                    request.put("stockId", item.getStockId());
                    request.put("quantity", item.getQuantity());
                    return request;
                })
                .collect(Collectors.toList());

        Map<String, Object> stockCheckRequest = new HashMap<>();
        stockCheckRequest.put("items", stockCheckRequests);

        ResponseEntity<Map<String, Object>> stockResponse = stockServiceClient.reserveStock(stockCheckRequest);

        if (!stockResponse.getStatusCode().is2xxSuccessful() ||
                !(Boolean) stockResponse.getBody().get("success")) {
            throw new IllegalStateException("Not enough stock available: " +
                    stockResponse.getBody().get("message"));
        }

        // 2. Create order
        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("CREATED");

        List<OrderItem> orderItems = new ArrayList<>();
        double totalPrice = 0.0;
        List<Long> reservedStockIds = new ArrayList<>();

        try {
            // 3. Create order items from reserved stocks
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> reservedStocks = (List<Map<String, Object>>) stockResponse.getBody().get("reservedStocks");
            
            for (StockItemRequest itemRequest : orderRequest.getItems()) {
                // Find the corresponding reserved stock
                Map<String, Object> reservedStock = reservedStocks.stream()
                        .filter(rs -> rs.get("stockId").toString().equals(itemRequest.getStockId().toString()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("Reserved stock not found for ID: " + itemRequest.getStockId()));

                // Create order item
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setStockId(itemRequest.getStockId());
                orderItem.setProductId(Long.parseLong(reservedStock.get("productId").toString()));
                orderItem.setProductName(reservedStock.get("productName").toString());
                orderItem.setPrice(Double.parseDouble(reservedStock.get("price").toString()));
                orderItem.setQuantity(itemRequest.getQuantity());

                orderItems.add(orderItem);
                totalPrice += orderItem.getPrice() * itemRequest.getQuantity();

                // Collect stock IDs for confirmation
                if (stockResponse.getBody().get("reservedStockIds") instanceof List) {
                    ((List<?>) stockResponse.getBody().get("reservedStockIds"))
                            .stream()
                            .filter(Objects::nonNull)
                            .map(Object::toString)
                            .map(Long::parseLong)
                            .forEach(reservedStockIds::add);
                }
            }

            order.setItems(orderItems);
            order.setTotalPrice(totalPrice);

            // 5. Save the order
            Order savedOrder = orderRepository.save(order);

            // 6. Confirm stock reservation
            if (!reservedStockIds.isEmpty()) {
                Map<String, Object> confirmRequest = new HashMap<>();
                confirmRequest.put("reservedStockIds", reservedStockIds);
                confirmRequest.put("orderId", savedOrder.getId());
                ResponseEntity<Map<String, Object>> confirmResponse = stockServiceClient.confirmReservation(confirmRequest);
                
                if (!confirmResponse.getStatusCode().is2xxSuccessful() || 
                    !(Boolean) confirmResponse.getBody().get("success")) {
                    throw new RuntimeException("Failed to confirm stock reservation: " + 
                        confirmResponse.getBody().get("message"));
                }
            }

            log.info("Order created successfully with ID: {}", savedOrder.getId());
            return savedOrder;
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage());

            // Cancel reservation if order creation fails
            if (!reservedStockIds.isEmpty()) {
                try {
                    Map<String, Object> cancelRequest = new HashMap<>();
                    cancelRequest.put("reservedStockIds", reservedStockIds);
                    cancelRequest.put("reason", "Order creation failed");
                    ResponseEntity<Map<String, Object>> cancelResponse = stockServiceClient.cancelReservation(cancelRequest);
                    
                    if (!cancelResponse.getStatusCode().is2xxSuccessful() || 
                        !(Boolean) cancelResponse.getBody().get("success")) {
                        log.error("Failed to cancel stock reservation: {}", cancelResponse.getBody().get("message"));
                    }
                } catch (Exception ex) {
                    log.error("Failed to cancel stock reservation: {}", ex.getMessage());
                }
            }
            
            throw new RuntimeException("Failed to create order: " + e.getMessage(), e);
        }
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        log.info("Cancelling order: {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if ("CANCELLED".equals(order.getStatus())) {
            log.info("Order {} is already cancelled", orderId);
            return;
        }

        try {
            // Get all order items with their quantities
            Map<Long, Integer> productQuantities = order.getItems().stream()
                    .collect(Collectors.toMap(
                            OrderItem::getProductId,
                            OrderItem::getQuantity,
                            Integer::sum
                    ));

            // Prepare cancellation request
            Map<String, Object> cancelRequest = new HashMap<>();
            cancelRequest.put("orderId", orderId);
            cancelRequest.put("productQuantities", productQuantities);
            cancelRequest.put("reason", "Order cancellation");
            
            // Call inventory service to cancel reservations
            ResponseEntity<Map<String, Object>> response = stockServiceClient.cancelReservation(cancelRequest);
            
            if (!response.getStatusCode().is2xxSuccessful() || 
                !(Boolean) response.getBody().get("success")) {
                log.warn("Failed to return stock for order {}: {}", orderId, response.getBody().get("message"));
                // Continue with order cancellation even if stock return fails
            } else {
                log.info("Successfully returned stock for order: {}", orderId);
            }
        } catch (Exception e) {
            log.error("Failed to return stock for order {}: {}", orderId, e.getMessage());
            throw new RuntimeException("Failed to cancel order due to stock update error", e);
        }
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        log.info("Order {} has been cancelled", orderId);
    }
}
