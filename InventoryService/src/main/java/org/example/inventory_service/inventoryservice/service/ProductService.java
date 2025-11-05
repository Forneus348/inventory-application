package org.example.inventory_service.inventoryservice.service;

import org.example.inventory_service.inventoryservice.dto.ProductDto;
import org.example.inventory_service.inventoryservice.dto.enums.Category;
import org.example.inventory_service.inventoryservice.entity.Product;
import org.example.inventory_service.inventoryservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public boolean validateProductIds(List<Long> productIds) {
        return productIds.stream()
                .allMatch(id -> productRepository.existsById(id));
    }

    public List<Product> findByNameSubstring(String name) {
        try {
            return productRepository.findByNameContainingIgnoreCase(name);
        } catch (Exception exception) {
            return List.of(new Product());
        }
    }

    public List<Product> findByCategory(String category) {
        try {
            // Convert the input to uppercase to match enum names
            String normalizedCategory = category.toUpperCase().trim();
            // Convert to enum
            Category categoryEnum = Category.valueOf(normalizedCategory);
            return productRepository.findByCategory(categoryEnum);
        } catch (IllegalArgumentException e) {
            // Invalid category value
            return List.of();
        } catch (Exception exception) {
            exception.printStackTrace();
            return List.of();
        }
    }

    public List<Product> findAll() {
        try {
            return productRepository.findAll();
        } catch (Exception exception) {
            return List.of(new Product());
        }
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product findBySku(String sku) {
        return productRepository.findBySku(sku).orElse(null);
    }

    public Product create(ProductDto productDto) {
        try {
            if (productRepository.findBySku(productDto.getSku()).isPresent()) {
                return null;
            }

            Product product = new Product();
            product.setName(productDto.getName());
            product.setSku(productDto.getSku());
            product.setCategory(productDto.getCategory());

            return productRepository.save(product);

        } catch (Exception exception) {
            System.err.println("Error creating product: " + exception.getMessage());
            return null;
        }
    }

    public Product delete(Long id) {
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (optionalProduct.isEmpty()) return new Product();
        Product product = optionalProduct.get();
        productRepository.deleteById(id);

        return product;
    }

    public Product update(Long id, ProductDto productDto) {
        try {
            Product product = productRepository.findById(id)
                    .orElse(null);
            if (product == null) return null;

            // Проверяем, не используется ли SKU другим продуктом
            Optional<Product> existingBySku = productRepository.findBySku(productDto.getSku());
            if (existingBySku.isPresent() && !existingBySku.get().getId().equals(id)) {
                return null;
            }

            product.setName(productDto.getName());
            product.setSku(productDto.getSku());
            product.setCategory(productDto.getCategory());

            return productRepository.save(product);

        } catch (Exception exception) {
            System.err.println("Error updating product: " + exception.getMessage());
            return null;
        }
    }

    public boolean existsBySku(String sku) {
        try {
            return productRepository.existsBySku(sku);
        } catch (Exception exception) {
            System.err.println("Error checking product existence: " + exception.getMessage());
            return false;
        }
    }
}
