package com.example.order_service.dto;

import lombok.Data;

@Data
public class StockItemRequest {
    private Long stockId;
    private Integer quantity;
}
