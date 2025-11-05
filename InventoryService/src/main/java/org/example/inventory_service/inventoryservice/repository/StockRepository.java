package org.example.inventory_service.inventoryservice.repository;

import org.example.inventory_service.inventoryservice.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductId(Long productId);

    @Query("SELECT s FROM Stock s WHERE s.product.sku = :sku")
    Optional<Stock> findByProductSku(@Param("sku") String sku);

    @Query("SELECT s FROM Stock s WHERE s.quantity > :minQuantity")
    List<Stock> findByQuantityGreaterThan(@Param("minQuantity") Long minQuantity);

    void deleteByProductId(Long productId);
}