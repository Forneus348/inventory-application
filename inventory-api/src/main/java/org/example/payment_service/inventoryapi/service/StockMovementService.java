package org.example.payment_service.inventoryapi.service;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.entity.StockMovement;
import org.example.payment_service.inventoryapi.entity.Product;
import org.example.payment_service.inventoryapi.entity.Supplier;
import org.example.payment_service.inventoryapi.entity.Warehouse;
import org.example.payment_service.inventoryapi.enums.MovementType;
import org.example.payment_service.inventoryapi.mapper.InventoryMapper;
import org.example.payment_service.inventoryapi.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryMapper mapper;

    public List<StockMovementDto> getAllStockMovements() {
        return stockMovementRepository.findAll()
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public Optional<StockMovementDto> getStockMovementById(Long id) {
        return stockMovementRepository.findById(id)
                .map(mapper::toStockMovementDto);
    }

    public List<StockMovementDto> getStockMovementsByProductId(Long productId) {
        return stockMovementRepository.findByProductId(productId)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public List<StockMovementDto> getStockMovementsByType(MovementType type) {
        return stockMovementRepository.findByType(type)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public List<StockMovementDto> getStockMovementsByDateRange(LocalDate startDate, LocalDate endDate) {
        return stockMovementRepository.findByDateBetween(startDate, endDate)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public List<StockMovementDto> getStockMovementsByProductIdAndDateRange(Long productId, LocalDate startDate,
            LocalDate endDate) {
        return stockMovementRepository.findByProductIdAndDateBetween(productId, startDate, endDate)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public List<StockMovementDto> getStockMovementsByProductIdAndType(Long productId, MovementType type) {
        return stockMovementRepository.findByProductIdAndType(productId, type)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public List<StockMovementDto> getStockMovementsBySupplierId(Long supplierId) {
        return stockMovementRepository.findBySupplierId(supplierId)
                .stream()
                .map(mapper::toStockMovementDto)
                .collect(Collectors.toList());
    }

    public Integer getTotalQuantityByProductIdAndType(Long productId, MovementType type) {
        Integer total = stockMovementRepository.getTotalQuantityByProductIdAndType(productId, type);
        return total != null ? total : 0;
    }

    @Transactional
    public StockMovementDto createStockMovement(StockMovementCreateDto stockMovementDto) {
        if (stockMovementDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required for stock movement");
        }

        if (stockMovementDto.getType() == null) {
            throw new IllegalArgumentException("Movement type is required");
        }

        if (stockMovementDto.getQuantity() == null || stockMovementDto.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (stockMovementDto.getDate() == null) {
            stockMovementDto.setDate(LocalDate.now());
        }

        // Verify product exists
        if (!productRepository.existsById(stockMovementDto.getProductId())) {
            throw new IllegalArgumentException("Product not found with id: " + stockMovementDto.getProductId());
        }

        // Verify supplier exists if provided
        if (stockMovementDto.getSupplierId() != null) {
            if (!supplierRepository.existsById(stockMovementDto.getSupplierId())) {
                throw new IllegalArgumentException("Supplier not found with id: " + stockMovementDto.getSupplierId());
            }
        }

        // For OUT movements, check if enough stock is available
        if (stockMovementDto.getType() == MovementType.OUT) {
            Integer availableStock = warehouseRepository.getTotalQuantityByProductId(stockMovementDto.getProductId());
            if (availableStock == null || availableStock < stockMovementDto.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock. Available: " +
                        (availableStock != null ? availableStock : 0) + ", Required: "
                        + stockMovementDto.getQuantity());
            }
        }

        StockMovement stockMovement = mapper.toStockMovement(stockMovementDto);
        StockMovement savedMovement = stockMovementRepository.save(stockMovement);

        // Update warehouse quantity
        updateWarehouseQuantity(stockMovement);

        return mapper.toStockMovementDto(savedMovement);
    }

    @Transactional
    public void deleteStockMovement(Long id) {
        if (!stockMovementRepository.existsById(id)) {
            throw new IllegalArgumentException("Stock movement not found with id: " + id);
        }
        stockMovementRepository.deleteById(id);
    }

    public boolean stockMovementExists(Long id) {
        return stockMovementRepository.existsById(id);
    }

    private void updateWarehouseQuantity(StockMovement stockMovement) {
        // Find or create warehouse entry for the product
        List<Warehouse> warehouseItems = warehouseRepository.findByProductId(stockMovement.getProduct().getId());

        if (warehouseItems.isEmpty()) {
            // Create new warehouse entry
            Warehouse warehouse = new Warehouse();
            warehouse.setProduct(stockMovement.getProduct());
            warehouse.setQuantity(stockMovement.getType() == MovementType.IN ? stockMovement.getQuantity() : 0);
            warehouse.setLocation("Default");
            warehouseRepository.save(warehouse);
        } else {
            // Update existing warehouse entry
            Warehouse warehouse = warehouseItems.get(0);
            int newQuantity = warehouse.getQuantity();
            if (stockMovement.getType() == MovementType.IN) {
                newQuantity += stockMovement.getQuantity();
            } else {
                newQuantity -= stockMovement.getQuantity();
            }
            warehouse.setQuantity(Math.max(0, newQuantity));
            warehouseRepository.save(warehouse);
        }
    }
}