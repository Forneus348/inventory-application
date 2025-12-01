package org.example.inventory_service.inventoryservice.service;

import jakarta.transaction.Transactional;
import org.example.inventory_service.inventoryservice.entity.Stock;
import org.example.inventory_service.inventoryservice.entity.Product;
import org.example.inventory_service.inventoryservice.repository.StockRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final ProductService productService;

    public StockService(StockRepository stockRepository, ProductService productService) {
        this.stockRepository = stockRepository;
        this.productService = productService;
    }

    public List<Stock> findAll() {
        try {
            return stockRepository.findAll();
        } catch (Exception exception) {
            return List.of();
        }
    }

    public Stock findById(Long id) {
        return stockRepository.findById(id).orElse(null);
    }

    public Stock findByProductId(Long productId) {
        return stockRepository.findByProductId(productId).orElse(null);
    }

    public Stock findByProductSku(String sku) {
        try {
            return stockRepository.findByProductSku(sku).orElse(null);
        } catch (Exception exception) {
            return null;
        }
    }

    public List<Stock> findByQuantityGreaterThan(Long minQuantity) {
        try {
            return stockRepository.findByQuantityGreaterThan(minQuantity);
        } catch (Exception exception) {
            return List.of();
        }
    }

    public Stock create(Stock stock) {
        try {
            // Проверяем, существует ли уже stock для этого продукта
            if (stockRepository.findByProductId(stock.getProduct().getId()).isPresent()) {
                return null;
            }

            // Устанавливаем значения по умолчанию
            if (stock.getQuantity() == null)
                stock.setQuantity(0L);
            if (stock.getReservedQuantity() == null)
                stock.setReservedQuantity(0L);

            return stockRepository.save(stock);

        } catch (Exception exception) {
            System.err.println("Error creating stock: " + exception.getMessage());
            return null;
        }
    }

    public Stock createStockForProduct(Long productId, Long initialQuantity) {
        try {
            Product product = productService.findById(productId);
            if (product == null) {
                System.err.println("Product not found with id: " + productId);
                return null;
            }

            // Проверяем, существует ли уже stock для этого продукта
            if (stockRepository.findByProductId(productId).isPresent()) {
                System.err.println("Stock already exists for product id: " + productId);
                return null;
            }

            Stock stock = new Stock();
            stock.setProduct(product);
            stock.setQuantity(initialQuantity != null ? initialQuantity : 0L);
            stock.setReservedQuantity(0L);

            return stockRepository.save(stock);

        } catch (Exception exception) {
            System.err.println("Error creating stock for product: " + exception.getMessage());
            return null;
        }
    }

    public Stock updateQuantity(Long productId, Long newQuantity) {
        try {
            Stock stock = stockRepository.findByProductId(productId).orElse(null);
            if (stock == null) {
                System.err.println("Stock not found for product id: " + productId);
                return null;
            }

            if (newQuantity < 0) {
                System.err.println("Quantity cannot be negative: " + newQuantity);
                return null;
            }

            stock.setQuantity(newQuantity);
            return stockRepository.save(stock);

        } catch (Exception exception) {
            System.err.println("Error updating stock quantity: " + exception.getMessage());
            return null;
        }
    }

    @Transactional
    public Stock deleteByProductId(Long productId) {
        Optional<Stock> optionalStock = stockRepository.findByProductId(productId);
        if (optionalStock.isEmpty()) {
            return null;
        }
        Stock stock = optionalStock.get();
        stockRepository.deleteByProductId(productId);
        return stock;
    }
}