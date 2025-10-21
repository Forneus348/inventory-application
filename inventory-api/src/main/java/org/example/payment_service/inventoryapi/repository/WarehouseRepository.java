package org.example.payment_service.inventoryapi.repository;

import org.example.payment_service.inventoryapi.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    
    List<Warehouse> findByProductId(Long productId);
    
    Optional<Warehouse> findByProductIdAndLocation(Long productId, String location);
    
    @Query("SELECT w FROM Warehouse w WHERE w.quantity <= :threshold")
    List<Warehouse> findLowStockItems(@Param("threshold") Integer threshold);
    
    @Query("SELECT w FROM Warehouse w WHERE w.location = :location")
    List<Warehouse> findByLocation(@Param("location") String location);
    
    @Query("SELECT SUM(w.quantity) FROM Warehouse w WHERE w.product.id = :productId")
    Integer getTotalQuantityByProductId(@Param("productId") Long productId);
}