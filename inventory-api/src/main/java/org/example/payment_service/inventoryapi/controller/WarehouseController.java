package org.example.payment_service.inventoryapi.controller;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.service.WarehouseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/warehouse")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    public ResponseEntity<List<WarehouseDto>> getAllWarehouseItems() {
        try {
            List<WarehouseDto> warehouseItems = warehouseService.getAllWarehouseItems();
            return ResponseEntity.ok(warehouseItems); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseDto> getWarehouseItemById(@PathVariable Long id) {
        try {
            Optional<WarehouseDto> warehouseItem = warehouseService.getWarehouseItemById(id);
            if (warehouseItem.isPresent()) {
                return ResponseEntity.ok(warehouseItem.get()); // 200 OK
            } else {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<WarehouseDto>> getWarehouseItemsByProductId(@PathVariable Long productId) {
        try {
            List<WarehouseDto> warehouseItems = warehouseService.getWarehouseItemsByProductId(productId);
            return ResponseEntity.ok(warehouseItems); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}/location/{location}")
    public ResponseEntity<WarehouseDto> getWarehouseItemByProductIdAndLocation(
            @PathVariable Long productId, @PathVariable String location) {
        try {
            Optional<WarehouseDto> warehouseItem = warehouseService.getWarehouseItemByProductIdAndLocation(productId,
                    location);
            if (warehouseItem.isPresent()) {
                return ResponseEntity.ok(warehouseItem.get()); // 200 OK
            } else {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<WarehouseDto>> getLowStockItems(@RequestParam(defaultValue = "10") Integer threshold) {
        try {
            List<WarehouseDto> lowStockItems = warehouseService.getLowStockItems(threshold);
            return ResponseEntity.ok(lowStockItems); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<List<WarehouseDto>> getWarehouseItemsByLocation(@PathVariable String location) {
        try {
            List<WarehouseDto> warehouseItems = warehouseService.getWarehouseItemsByLocation(location);
            return ResponseEntity.ok(warehouseItems); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/product/{productId}/total-quantity")
    public ResponseEntity<Integer> getTotalQuantityByProductId(@PathVariable Long productId) {
        try {
            Integer totalQuantity = warehouseService.getTotalQuantityByProductId(productId);
            return ResponseEntity.ok(totalQuantity); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @PostMapping
    public ResponseEntity<WarehouseDto> createWarehouseItem(@RequestBody WarehouseCreateDto warehouseDto) {
        try {
            WarehouseDto createdWarehouseItem = warehouseService.createWarehouseItem(warehouseDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdWarehouseItem); // 201 Created
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<WarehouseDto> updateWarehouseItem(@PathVariable Long id,
            @RequestBody WarehouseUpdateDto warehouseDto) {
        try {
            WarehouseDto updatedWarehouseItem = warehouseService.updateWarehouseItem(id, warehouseDto);
            return ResponseEntity.ok(updatedWarehouseItem); // 200 OK
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouseItem(@PathVariable Long id) {
        try {
            warehouseService.deleteWarehouseItem(id);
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
    public ResponseEntity<Boolean> warehouseItemExists(@PathVariable Long id) {
        try {
            boolean exists = warehouseService.warehouseItemExists(id);
            return ResponseEntity.ok(exists); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }
}