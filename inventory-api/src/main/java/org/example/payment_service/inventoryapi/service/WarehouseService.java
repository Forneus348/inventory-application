package org.example.payment_service.inventoryapi.service;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.entity.Warehouse;
import org.example.payment_service.inventoryapi.entity.Product;
import org.example.payment_service.inventoryapi.mapper.InventoryMapper;
import org.example.payment_service.inventoryapi.repository.WarehouseRepository;
import org.example.payment_service.inventoryapi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final InventoryMapper mapper;

    public List<WarehouseDto> getAllWarehouseItems() {
        return warehouseRepository.findAll()
                .stream()
                .map(mapper::toWarehouseDto)
                .collect(Collectors.toList());
    }

    public Optional<WarehouseDto> getWarehouseItemById(Long id) {
        return warehouseRepository.findById(id)
                .map(mapper::toWarehouseDto);
    }

    public List<WarehouseDto> getWarehouseItemsByProductId(Long productId) {
        return warehouseRepository.findByProductId(productId)
                .stream()
                .map(mapper::toWarehouseDto)
                .collect(Collectors.toList());
    }

    public Optional<WarehouseDto> getWarehouseItemByProductIdAndLocation(Long productId, String location) {
        return warehouseRepository.findByProductIdAndLocation(productId, location)
                .map(mapper::toWarehouseDto);
    }

    public List<WarehouseDto> getLowStockItems(Integer threshold) {
        return warehouseRepository.findLowStockItems(threshold)
                .stream()
                .map(mapper::toWarehouseDto)
                .collect(Collectors.toList());
    }

    public List<WarehouseDto> getWarehouseItemsByLocation(String location) {
        return warehouseRepository.findByLocation(location)
                .stream()
                .map(mapper::toWarehouseDto)
                .collect(Collectors.toList());
    }

    public Integer getTotalQuantityByProductId(Long productId) {
        Integer total = warehouseRepository.getTotalQuantityByProductId(productId);
        return total != null ? total : 0;
    }

    @Transactional
    public WarehouseDto createWarehouseItem(WarehouseCreateDto warehouseDto) {
        if (warehouseDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required for warehouse item");
        }

        if (warehouseDto.getQuantity() == null || warehouseDto.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity must be non-negative");
        }

        // Verify product exists
        if (!productRepository.existsById(warehouseDto.getProductId())) {
            throw new IllegalArgumentException("Product not found with id: " + warehouseDto.getProductId());
        }

        // Check if warehouse item with same product and location already exists
        if (warehouseDto.getLocation() != null && !warehouseDto.getLocation().trim().isEmpty()) {
            Optional<Warehouse> existingItem = warehouseRepository.findByProductIdAndLocation(
                    warehouseDto.getProductId(), warehouseDto.getLocation());
            if (existingItem.isPresent()) {
                throw new IllegalArgumentException("Warehouse item already exists for product " +
                        warehouseDto.getProductId() + " at location " + warehouseDto.getLocation());
            }
        }

        Warehouse warehouse = mapper.toWarehouse(warehouseDto);
        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return mapper.toWarehouseDto(savedWarehouse);
    }

    @Transactional
    public WarehouseDto updateWarehouseItem(Long id, WarehouseUpdateDto warehouseDto) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse item not found with id: " + id));

        if (warehouseDto.getQuantity() != null) {
            if (warehouseDto.getQuantity() < 0) {
                throw new IllegalArgumentException("Quantity must be non-negative");
            }
        }

        if (warehouseDto.getProductId() != null) {
            // Verify product exists
            if (!productRepository.existsById(warehouseDto.getProductId())) {
                throw new IllegalArgumentException("Product not found with id: " + warehouseDto.getProductId());
            }
        }

        mapper.updateWarehouseFromDto(warehouse, warehouseDto);
        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return mapper.toWarehouseDto(savedWarehouse);
    }

    @Transactional
    public void deleteWarehouseItem(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new IllegalArgumentException("Warehouse item not found with id: " + id);
        }
        warehouseRepository.deleteById(id);
    }

    public boolean warehouseItemExists(Long id) {
        return warehouseRepository.existsById(id);
    }
}