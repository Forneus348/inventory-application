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
        // 1) Проверяем доступность и уменьшаем остаток по каждому stockId
        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("CREATED");

        List<OrderItem> orderItems = new ArrayList<>();
        double totalPrice = 0.0;
        // Для отката в случае ошибки сохраним, что мы уменьшили
        List<Map<String, Object>> decreased = new ArrayList<>(); // productId, prevQty, newQty

        try {
            // Для каждого запрошенного товара по stockId проверяем и уменьшаем количество
            for (StockItemRequest itemRequest : orderRequest.getItems()) {
                ResponseEntity<Map<String, Object>> stockResp = stockServiceClient.getStockById(itemRequest.getStockId());
                if (stockResp == null || !stockResp.getStatusCode().is2xxSuccessful() || stockResp.getBody() == null) {
                    throw new IllegalStateException("Stock service response error for stockId=" + itemRequest.getStockId());
                }

                Object dataObj = stockResp.getBody().get("data");
                if (!(dataObj instanceof Map)) {
                    throw new IllegalStateException("Invalid stock payload for stockId=" + itemRequest.getStockId());
                }
                Map<String, Object> stockData = (Map<String, Object>) dataObj;

                // Текущий остаток
                long currentQty = Long.parseLong(stockData.get("quantity").toString());
                long requested = itemRequest.getQuantity().longValue();
                if (requested <= 0) {
                    throw new IllegalArgumentException("Quantity must be positive for stockId=" + itemRequest.getStockId());
                }
                if (requested > currentQty) {
                    throw new IllegalStateException("Not enough stock for stockId=" + itemRequest.getStockId());
                }

                // Достаём product из ответа склада
                Object productObj = stockData.get("product");
                if (!(productObj instanceof Map)) {
                    throw new IllegalStateException("Invalid product payload inside stock for stockId=" + itemRequest.getStockId());
                }
                Map<String, Object> productMap = (Map<String, Object>) productObj;
                Long productId = Long.parseLong(productMap.get("id").toString());
                String productName = productMap.get("name").toString();

                long newQty = currentQty - requested;
                ResponseEntity<Map<String, Object>> updResp = stockServiceClient.updateQuantity(productId, newQty);
                if (updResp == null || !updResp.getStatusCode().is2xxSuccessful()) {
                    throw new IllegalStateException("Failed to update stock quantity for productId=" + productId);
                }
                decreased.add(Map.of("productId", productId, "prev", currentQty, "next", newQty));

                // Создаём позицию заказа (цены нет в ответе склада — ставим 0.0 или подтягиваем из ProductService при необходимости)
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setStockId(itemRequest.getStockId());
                orderItem.setProductId(productId);
                orderItem.setProductName(productName);
                orderItem.setPrice(0.0);
                orderItem.setQuantity(itemRequest.getQuantity());

                orderItems.add(orderItem);
                totalPrice += orderItem.getPrice() * itemRequest.getQuantity();
            }

            order.setItems(orderItems);
            order.setTotalPrice(totalPrice);
            // 2) Сохраняем заказ после успешных обновлений на складе
            Order savedOrder = orderRepository.save(order);
            log.info("Order created successfully with ID: {}", savedOrder.getId());
            return savedOrder;
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage());
            // Попробуем откатить уменьшения количества (best-effort)
            for (Map<String, Object> d : decreased) {
                try {
                    Long productId = Long.parseLong(d.get("productId").toString());
                    long prev = Long.parseLong(d.get("prev").toString());
                    stockServiceClient.updateQuantity(productId, prev);
                } catch (Exception ex) {
                    log.warn("Rollback stock update failed: {}", ex.getMessage());
                }
            }
            
            throw new RuntimeException("Failed to create order: " + e.getMessage(), e);
        }
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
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
            // Суммируем количества по продуктам
            Map<Long, Integer> productQuantities = order.getItems().stream()
                    .collect(Collectors.toMap(
                            OrderItem::getProductId,
                            OrderItem::getQuantity,
                            Integer::sum
                    ));

            // Возвращаем количество на складе: current + ordered
            for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
                Long productId = entry.getKey();
                Integer qtyToReturn = entry.getValue();

                ResponseEntity<Map<String, Object>> stockByProduct = stockServiceClient.getStockByProductId(productId);
                if (stockByProduct == null || !stockByProduct.getStatusCode().is2xxSuccessful() || stockByProduct.getBody() == null) {
                    log.warn("Stock not found for productId={}, cannot return quantity", productId);
                    continue;
                }
                Object dataObj = stockByProduct.getBody().get("data");
                if (!(dataObj instanceof Map)) {
                    log.warn("Invalid stock payload for productId={}, cannot return quantity", productId);
                    continue;
                }
                Map<String, Object> stockData = (Map<String, Object>) dataObj;
                long currentQty = Long.parseLong(stockData.get("quantity").toString());
                long newQty = currentQty + qtyToReturn.longValue();
                stockServiceClient.updateQuantity(productId, newQty);
            }
            log.info("Successfully returned stock for order: {}", orderId);
        } catch (Exception e) {
            log.error("Failed to return stock for order {}: {}", orderId, e.getMessage());
            throw new RuntimeException("Failed to cancel order due to stock update error", e);
        }
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        log.info("Order {} has been cancelled", orderId);
    }
}
