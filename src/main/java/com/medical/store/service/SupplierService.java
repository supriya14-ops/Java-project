package com.medical.store.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medical.store.dto.SupplierDto;
import com.medical.store.model.Supplier;
import com.medical.store.repository.SupplierRepository;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public Optional<Supplier> getSupplierById(Long id) {
        return supplierRepository.findById(id);
    }

    public Supplier saveSupplier(SupplierDto supplierDto) {
        Supplier supplier = new Supplier();
        if (supplierDto.getId() != null) {
            supplier = supplierRepository.findById(supplierDto.getId()).orElse(new Supplier());
        }

        supplier.setName(supplierDto.getName());
        supplier.setContactNumber(supplierDto.getContactNumber());
        supplier.setEmail(supplierDto.getEmail());
        supplier.setAddress(supplierDto.getAddress());

        return supplierRepository.save(supplier);
    }

    public void deleteSupplier(Long id) {
        supplierRepository.deleteById(id);
    }
}
