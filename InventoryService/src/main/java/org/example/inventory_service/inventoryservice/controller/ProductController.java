package org.example.inventory_service.inventoryservice.controller;

import org.example.inventory_service.inventoryservice.dto.ProductDto;
import org.example.inventory_service.inventoryservice.entity.Product;
import org.example.inventory_service.inventoryservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/products")
public class ProductController {

    @Autowired
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateProducts(@RequestBody List<Long> productIds) {
        boolean allExist = productService.validateProductIds(productIds);

        if (!allExist) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Some products not found"),
                    false);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                true);
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/search/{name}")
    public ResponseEntity<Map<String, Object>> findByName(@PathVariable String name) {
        List<Product> products = productService.findByNameSubstring(name);

        if (products.isEmpty()) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("No products found"),
                    products);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else {
            Map<String, Object> response = createResponse(
                    HttpStatus.OK.value(),
                    List.of(),
                    products);
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping(path = "/category/{category}")
    public ResponseEntity<Map<String, Object>> findByCategory(@PathVariable String category) {
        List<Product> products = productService.findByCategory(category);
        if (products == null || products.isEmpty() || (products.size() == 1 && products.get(0) == null)) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("No products found in category: " + category),
                    List.of()
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), products));
    }

    @GetMapping(path = "/sku/{sku}")
    public ResponseEntity<Map<String, Object>> findBySku(@PathVariable String sku) {
        Product product = productService.findBySku(sku);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with SKU: " + sku),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), product));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<Product> products = productService.findAll();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), products));
    }

    @GetMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), product));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody ProductDto productDto) {
        Product product = productService.create(productDto);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Invalid product data or SKU already exists"),
                    null);
            return ResponseEntity.badRequest().body(response);
        }
        Map<String, Object> response = createResponse(
                HttpStatus.CREATED.value(),
                List.of(),
                product);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable(name = "id") Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        Product deletedProduct = productService.delete(id);
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), deletedProduct));
    }

    @PutMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @RequestBody ProductDto productDto) {
        Product existingProduct = productService.findById(id);
        if (existingProduct == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Product not found with id: " + id),
                    null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Product updatedProduct = productService.update(id, productDto);
        if (updatedProduct == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Failed to update product - SKU may already exist"),
                    null);
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), updatedProduct));
    }

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }
}