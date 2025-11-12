package com.example.order_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long id;
    private Long stockId;  // ID of the stock item in the inventory
    private Long productId;
    private String productName;
    private Double price;
    private Integer quantity;
}