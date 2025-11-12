package com.example.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "inventory-service", url = "${product-service.url}")
public interface StockServiceClient {
    
    @GetMapping("/api/stocks/product/{productId}")
    ResponseEntity<Map<String, Object>> getStockByProductId(@PathVariable Long productId);
    
    @PostMapping("/api/stocks/reserve")
    ResponseEntity<Map<String, Object>> reserveStock(@RequestBody Map<String, Object> request);
    
    @PostMapping("/api/stocks/confirm-reservation")
    ResponseEntity<Map<String, Object>> confirmReservation(@RequestBody Map<String, Object> request);
    
    @PostMapping("/api/stocks/cancel-reservation")
    ResponseEntity<Map<String, Object>> cancelReservation(@RequestBody Map<String, Object> request);
}
