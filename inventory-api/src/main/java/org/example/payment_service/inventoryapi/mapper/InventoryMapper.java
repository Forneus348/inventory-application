package org.example.payment_service.inventoryapi.mapper;

import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.entity.*;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    // Product mappers
    public ProductDto toProductDto(Product product) {
        if (product == null)
            return null;

        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setMinStockLevel(product.getMinStockLevel());
        return dto;
    }

    public Product toProduct(ProductCreateDto dto) {
        if (dto == null)
            return null;

        Product product = new Product();
        product.setName(dto.getName());
        product.setCategory(dto.getCategory());
        product.setMinStockLevel(dto.getMinStockLevel());
        return product;
    }

    public void updateProductFromDto(Product product, ProductUpdateDto dto) {
        if (product == null || dto == null)
            return;

        if (dto.getName() != null) {
            product.setName(dto.getName());
        }
        if (dto.getCategory() != null) {
            product.setCategory(dto.getCategory());
        }
        if (dto.getMinStockLevel() != null) {
            product.setMinStockLevel(dto.getMinStockLevel());
        }
    }

    // Supplier mappers
    public SupplierDto toSupplierDto(Supplier supplier) {
        if (supplier == null)
            return null;

        SupplierDto dto = new SupplierDto();
        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setContact(supplier.getContact());
        return dto;
    }

    public Supplier toSupplier(SupplierCreateDto dto) {
        if (dto == null)
            return null;

        Supplier supplier = new Supplier();
        supplier.setName(dto.getName());
        supplier.setContact(dto.getContact());
        return supplier;
    }

    public void updateSupplierFromDto(Supplier supplier, SupplierUpdateDto dto) {
        if (supplier == null || dto == null)
            return;

        if (dto.getName() != null) {
            supplier.setName(dto.getName());
        }
        if (dto.getContact() != null) {
            supplier.setContact(dto.getContact());
        }
    }

    // Warehouse mappers
    public WarehouseDto toWarehouseDto(Warehouse warehouse) {
        if (warehouse == null)
            return null;

        WarehouseDto dto = new WarehouseDto();
        dto.setId(warehouse.getId());
        dto.setProductId(warehouse.getProduct().getId());
        dto.setProductName(warehouse.getProduct().getName());
        dto.setQuantity(warehouse.getQuantity());
        dto.setLocation(warehouse.getLocation());
        return dto;
    }

    public Warehouse toWarehouse(WarehouseCreateDto dto) {
        if (dto == null)
            return null;

        Warehouse warehouse = new Warehouse();
        Product product = new Product();
        product.setId(dto.getProductId());
        warehouse.setProduct(product);
        warehouse.setQuantity(dto.getQuantity());
        warehouse.setLocation(dto.getLocation());
        return warehouse;
    }

    public void updateWarehouseFromDto(Warehouse warehouse, WarehouseUpdateDto dto) {
        if (warehouse == null || dto == null)
            return;

        if (dto.getProductId() != null) {
            Product product = new Product();
            product.setId(dto.getProductId());
            warehouse.setProduct(product);
        }
        if (dto.getQuantity() != null) {
            warehouse.setQuantity(dto.getQuantity());
        }
        if (dto.getLocation() != null) {
            warehouse.setLocation(dto.getLocation());
        }
    }

    // StockMovement mappers
    public StockMovementDto toStockMovementDto(StockMovement stockMovement) {
        if (stockMovement == null)
            return null;

        StockMovementDto dto = new StockMovementDto();
        dto.setId(stockMovement.getId());
        dto.setProductId(stockMovement.getProduct().getId());
        dto.setProductName(stockMovement.getProduct().getName());
        dto.setType(stockMovement.getType());
        dto.setQuantity(stockMovement.getQuantity());
        dto.setDate(stockMovement.getDate());

        if (stockMovement.getSupplier() != null) {
            dto.setSupplierId(stockMovement.getSupplier().getId());
            dto.setSupplierName(stockMovement.getSupplier().getName());
        }

        return dto;
    }

    public StockMovement toStockMovement(StockMovementCreateDto dto) {
        if (dto == null)
            return null;

        StockMovement stockMovement = new StockMovement();

        Product product = new Product();
        product.setId(dto.getProductId());
        stockMovement.setProduct(product);

        stockMovement.setType(dto.getType());
        stockMovement.setQuantity(dto.getQuantity());
        stockMovement.setDate(dto.getDate());

        if (dto.getSupplierId() != null) {
            Supplier supplier = new Supplier();
            supplier.setId(dto.getSupplierId());
            stockMovement.setSupplier(supplier);
        }

        return stockMovement;
    }
}