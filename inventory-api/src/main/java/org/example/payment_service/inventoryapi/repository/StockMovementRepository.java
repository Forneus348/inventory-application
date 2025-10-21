package org.example.payment_service.inventoryapi.repository;

import org.example.payment_service.inventoryapi.entity.StockMovement;
import org.example.payment_service.inventoryapi.enums.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    
    List<StockMovement> findByProductId(Long productId);
    
    List<StockMovement> findByType(MovementType type);
    
    List<StockMovement> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<StockMovement> findByProductIdAndDateBetween(Long productId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.product.id = :productId AND sm.type = :type")
    List<StockMovement> findByProductIdAndType(@Param("productId") Long productId, @Param("type") MovementType type);
    
    @Query("SELECT SUM(sm.quantity) FROM StockMovement sm WHERE sm.product.id = :productId AND sm.type = :type")
    Integer getTotalQuantityByProductIdAndType(@Param("productId") Long productId, @Param("type") MovementType type);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.supplier.id = :supplierId")
    List<StockMovement> findBySupplierId(@Param("supplierId") Long supplierId);
}