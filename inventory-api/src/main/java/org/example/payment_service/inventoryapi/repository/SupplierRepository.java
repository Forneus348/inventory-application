package org.example.payment_service.inventoryapi.repository;

import org.example.payment_service.inventoryapi.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    
    Optional<Supplier> findByName(String name);
    
    @Query("SELECT s FROM Supplier s WHERE s.name LIKE %:name%")
    List<Supplier> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT s FROM Supplier s WHERE s.contact IS NOT NULL AND s.contact != ''")
    List<Supplier> findSuppliersWithContact();
}