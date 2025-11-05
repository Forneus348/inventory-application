package org.example.inventory_service.inventoryservice.service;

import org.example.inventory_service.inventoryservice.dto.enums.Category;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class CategoryService {

    public List<Category> findAll() {
        try {
            return Arrays.asList(Category.values());
        } catch (Exception exception) {
            return List.of();
        }
    }

    public Category findByName(String categoryName) {
        try {
            return Category.valueOf(categoryName.toUpperCase());
        } catch (Exception exception) {
            return null;
        }
    }

    public boolean isValidCategory(String categoryName) {
        try {
            Category.valueOf(categoryName.toUpperCase());
            return true;
        } catch (Exception exception) {
            return false;
        }
    }
}