package org.example.payment_service.inventoryapi.service;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.entity.Product;
import org.example.payment_service.inventoryapi.mapper.InventoryMapper;
import org.example.payment_service.inventoryapi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryMapper mapper;

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(mapper::toProductDto)
                .collect(Collectors.toList());
    }

    public Optional<ProductDto> getProductById(Long id) {
        return productRepository.findById(id)
                .map(mapper::toProductDto);
    }

    public Optional<ProductDto> getProductByName(String name) {
        return productRepository.findByName(name)
                .map(mapper::toProductDto);
    }

    public List<ProductDto> getProductsByCategory(String category) {
        return productRepository.findByCategory(category)
                .stream()
                .map(mapper::toProductDto)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsWithMinStockLevel() {
        return productRepository.findProductsWithMinStockLevel()
                .stream()
                .map(mapper::toProductDto)
                .collect(Collectors.toList());
    }

    public List<ProductDto> searchProductsByName(String name) {
        return productRepository.findByNameContaining(name)
                .stream()
                .map(mapper::toProductDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto createProduct(ProductCreateDto productDto) {
        if (productDto.getName() == null || productDto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (productDto.getCategory() == null || productDto.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Product category cannot be null or empty");
        }

        // Check if product with same name already exists
        if (productRepository.findByName(productDto.getName()).isPresent()) {
            throw new IllegalArgumentException("Product with name '" + productDto.getName() + "' already exists");
        }

        Product product = mapper.toProduct(productDto);
        Product savedProduct = productRepository.save(product);
        return mapper.toProductDto(savedProduct);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductUpdateDto productDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

        if (productDto.getName() != null && !productDto.getName().trim().isEmpty()) {
            // Check if another product with same name exists
            Optional<Product> existingProduct = productRepository.findByName(productDto.getName());
            if (existingProduct.isPresent() && !existingProduct.get().getId().equals(id)) {
                throw new IllegalArgumentException("Product with name '" + productDto.getName() + "' already exists");
            }
        }

        mapper.updateProductFromDto(product, productDto);
        Product savedProduct = productRepository.save(product);
        return mapper.toProductDto(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public boolean productExists(Long id) {
        return productRepository.existsById(id);
    }
}