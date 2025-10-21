package org.example.payment_service.inventoryapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.payment_service.inventoryapi.enums.MovementType;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementCreateDto {
    private Long productId;
    private MovementType type;
    private Integer quantity;
    private LocalDate date;
    private Long supplierId;
}