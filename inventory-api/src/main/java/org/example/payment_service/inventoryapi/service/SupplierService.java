package org.example.payment_service.inventoryapi.service;

import lombok.RequiredArgsConstructor;
import org.example.payment_service.inventoryapi.dto.*;
import org.example.payment_service.inventoryapi.entity.Supplier;
import org.example.payment_service.inventoryapi.mapper.InventoryMapper;
import org.example.payment_service.inventoryapi.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final InventoryMapper mapper;

    public List<SupplierDto> getAllSuppliers() {
        return supplierRepository.findAll()
                .stream()
                .map(mapper::toSupplierDto)
                .collect(Collectors.toList());
    }

    public Optional<SupplierDto> getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .map(mapper::toSupplierDto);
    }

    public Optional<SupplierDto> getSupplierByName(String name) {
        return supplierRepository.findByName(name)
                .map(mapper::toSupplierDto);
    }

    public List<SupplierDto> searchSuppliersByName(String name) {
        return supplierRepository.findByNameContaining(name)
                .stream()
                .map(mapper::toSupplierDto)
                .collect(Collectors.toList());
    }

    public List<SupplierDto> getSuppliersWithContact() {
        return supplierRepository.findSuppliersWithContact()
                .stream()
                .map(mapper::toSupplierDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public SupplierDto createSupplier(SupplierCreateDto supplierDto) {
        if (supplierDto.getName() == null || supplierDto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name cannot be null or empty");
        }

        // Check if supplier with same name already exists
        if (supplierRepository.findByName(supplierDto.getName()).isPresent()) {
            throw new IllegalArgumentException("Supplier with name '" + supplierDto.getName() + "' already exists");
        }

        Supplier supplier = mapper.toSupplier(supplierDto);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return mapper.toSupplierDto(savedSupplier);
    }

    @Transactional
    public SupplierDto updateSupplier(Long id, SupplierUpdateDto supplierDto) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found with id: " + id));

        if (supplierDto.getName() != null && !supplierDto.getName().trim().isEmpty()) {
            // Check if another supplier with same name exists
            Optional<Supplier> existingSupplier = supplierRepository.findByName(supplierDto.getName());
            if (existingSupplier.isPresent() && !existingSupplier.get().getId().equals(id)) {
                throw new IllegalArgumentException("Supplier with name '" + supplierDto.getName() + "' already exists");
            }
        }

        mapper.updateSupplierFromDto(supplier, supplierDto);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return mapper.toSupplierDto(savedSupplier);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new IllegalArgumentException("Supplier not found with id: " + id);
        }
        supplierRepository.deleteById(id);
    }

    public boolean supplierExists(Long id) {
        return supplierRepository.existsById(id);
    }
}