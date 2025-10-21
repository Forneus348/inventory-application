package org.example.payment_service.inventoryapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseUpdateDto {
    private Long productId;
    private Integer quantity;
    private String location;
}