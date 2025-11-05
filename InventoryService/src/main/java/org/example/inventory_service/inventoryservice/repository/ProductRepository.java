package org.example.inventory_service.inventoryservice.repository;

import org.example.inventory_service.inventoryservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Product> findByCategory(org.example.inventory_service.inventoryservice.dto.enums.Category category);

    List<Product> findByName(String name);

    List<Product> findByNameIgnoreCase(String name);

    List<Product> findByNameContainingIgnoreCase(String namePart);

    @Query("SELECT p FROM Product p WHERE p.sku IN :skus")
    List<Product> findBySkus(@Param("skus") List<String> skus);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.category = :category")
    Long countByCategory(@Param("category") String category);
}
