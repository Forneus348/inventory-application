package org.example.payment_service.inventoryapi.controller;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.enums.MovementType;
import org.example.payment_service.inventoryapi.service.StockMovementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @GetMapping
    public ResponseEntity<List<StockMovementDto>> getAllStockMovements() {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getAllStockMovements();
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockMovementDto> getStockMovementById(@PathVariable Long id) {
        try {
            Optional<StockMovementDto> stockMovement = stockMovementService.getStockMovementById(id);
            if (stockMovement.isPresent()) {
                return ResponseEntity.ok(stockMovement.get()); // 200 OK
            } else {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsByProductId(@PathVariable Long productId) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsByProductId(productId);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsByType(@PathVariable MovementType type) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsByType(type);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsByDateRange(startDate, endDate);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}/date-range")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsByProductIdAndDateRange(
            @PathVariable Long productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsByProductIdAndDateRange(productId, startDate, endDate);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}/type/{type}")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsByProductIdAndType(
            @PathVariable Long productId, @PathVariable MovementType type) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsByProductIdAndType(productId, type);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<StockMovementDto>> getStockMovementsBySupplierId(@PathVariable Long supplierId) {
        try {
            List<StockMovementDto> stockMovements = stockMovementService.getStockMovementsBySupplierId(supplierId);
            return ResponseEntity.ok(stockMovements); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}/type/{type}/total-quantity")
    public ResponseEntity<Integer> getTotalQuantityByProductIdAndType(
            @PathVariable Long productId, @PathVariable MovementType type) {
        try {
            Integer totalQuantity = stockMovementService.getTotalQuantityByProductIdAndType(productId, type);
            return ResponseEntity.ok(totalQuantity); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @PostMapping
    public ResponseEntity<StockMovementDto> createStockMovement(@RequestBody StockMovementCreateDto stockMovementDto) {
        try {
            StockMovementDto createdStockMovement = stockMovementService.createStockMovement(stockMovementDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStockMovement); // 201 Created
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStockMovement(@PathVariable Long id) {
        try {
            stockMovementService.deleteStockMovement(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> stockMovementExists(@PathVariable Long id) {
        try {
            boolean exists = stockMovementService.stockMovementExists(id);
            return ResponseEntity.ok(exists); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }
}