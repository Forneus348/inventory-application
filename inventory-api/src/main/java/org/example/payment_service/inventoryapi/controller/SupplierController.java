package org.example.payment_service.inventoryapi.controller;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.service.SupplierService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public ResponseEntity<List<SupplierDto>> getAllSuppliers() {
        try {
            List<SupplierDto> suppliers = supplierService.getAllSuppliers();
            return ResponseEntity.ok(suppliers); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierDto> getSupplierById(@PathVariable Long id) {
        try {
            Optional<SupplierDto> supplier = supplierService.getSupplierById(id);
            if (supplier.isPresent()) {
                return ResponseEntity.ok(supplier.get()); // 200 OK
            } else {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<SupplierDto> getSupplierByName(@PathVariable String name) {
        try {
            Optional<SupplierDto> supplier = supplierService.getSupplierByName(name);
            if (supplier.isPresent()) {
                return ResponseEntity.ok(supplier.get()); // 200 OK
            } else {
                return ResponseEntity.notFound().build(); // 404 Not Found
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<SupplierDto>> searchSuppliersByName(@RequestParam String name) {
        try {
            List<SupplierDto> suppliers = supplierService.searchSuppliersByName(name);
            return ResponseEntity.ok(suppliers); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @GetMapping("/with-contact")
    public ResponseEntity<List<SupplierDto>> getSuppliersWithContact() {
        try {
            List<SupplierDto> suppliers = supplierService.getSuppliersWithContact();
            return ResponseEntity.ok(suppliers); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @PostMapping
    public ResponseEntity<SupplierDto> createSupplier(@RequestBody SupplierCreateDto supplierDto) {
        try {
            SupplierDto createdSupplier = supplierService.createSupplier(supplierDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSupplier); // 201 Created
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build(); // 400 Bad Request
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierDto> updateSupplier(@PathVariable Long id,
            @RequestBody SupplierUpdateDto supplierDto) {
        try {
            SupplierDto updatedSupplier = supplierService.updateSupplier(id, supplierDto);
            return ResponseEntity.ok(updatedSupplier); // 200 OK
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
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        try {
            supplierService.deleteSupplier(id);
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
    public ResponseEntity<Boolean> supplierExists(@PathVariable Long id) {
        try {
            boolean exists = supplierService.supplierExists(id);
            return ResponseEntity.ok(exists); // 200 OK
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500 Internal Server Error
        }
    }
}