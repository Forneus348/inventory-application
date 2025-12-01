package com.example.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "inventory-service", url = "${product-service.url}")
public interface StockServiceClient {
    
    @GetMapping("/api/stocks/product/{productId}")
    ResponseEntity<Map<String, Object>> getStockByProductId(@PathVariable Long productId);

    @GetMapping("/api/stocks/{id}")
    ResponseEntity<Map<String, Object>> getStockById(@PathVariable Long id);

    // Sets absolute quantity for the product's stock
    @PutMapping("/api/stocks/quantity/{productId}")
    ResponseEntity<Map<String, Object>> updateQuantity(@PathVariable Long productId, @RequestParam("quantity") Long quantity);
}
