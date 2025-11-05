package org.example.inventory_service.inventoryservice.controller;

import org.example.inventory_service.inventoryservice.dto.enums.Category;
import org.example.inventory_service.inventoryservice.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/categories")
public class CategoryController {

    @Autowired
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<Category> categories = categoryService.findAll();
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                categories.isEmpty() ? List.of("No categories found") : List.of(),
                categories
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "{name}")
    public ResponseEntity<Map<String, Object>> findByName(@PathVariable String name) {
        Category category = categoryService.findByName(name);
        if (category == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Category not found: " + name),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), category));
    }

    @PostMapping(path = "/validate")
    public ResponseEntity<Map<String, Object>> validateCategory(@RequestParam String categoryName) {
        boolean isValid = categoryService.isValidCategory(categoryName);
        if (isValid) {
            Map<String, Object> response = createResponse(
                    HttpStatus.OK.value(),
                    List.of(),
                    Map.of("category", categoryName, "isValid", isValid)
            );
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of(),
                    Map.of("category", categoryName, "isValid", isValid)
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }
}