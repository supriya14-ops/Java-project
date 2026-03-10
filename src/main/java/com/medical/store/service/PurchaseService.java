package com.medical.store.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medical.store.dto.PurchaseDto;
import com.medical.store.model.Medicine;
import com.medical.store.model.Purchase;
import com.medical.store.model.Supplier;
import com.medical.store.repository.MedicineRepository;
import com.medical.store.repository.PurchaseRepository;
import com.medical.store.repository.SupplierRepository;

@Service
public class PurchaseService {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Transactional
    public Purchase createPurchase(PurchaseDto purchaseDto) {
        Medicine medicine = medicineRepository.findById(purchaseDto.getMedicineId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        Supplier supplier;
        if (purchaseDto.getSupplierId() != null) {
            supplier = supplierRepository.findById(purchaseDto.getSupplierId())
                    .orElseThrow(() -> new RuntimeException("Supplier not found"));
        } else {
            // Find or create by name
            String name = purchaseDto.getSupplierName();
            supplier = supplierRepository.findByName(name)
                    .orElseGet(() -> {
                        Supplier newSupplier = new Supplier();
                        newSupplier.setName(name);
                        return supplierRepository.save(newSupplier);
                    });
        }

        // Update stock
        medicine.setQuantity(medicine.getQuantity() + purchaseDto.getQuantity());
        medicineRepository.save(medicine);

        // Create Purchase record
        Purchase purchase = new Purchase();
        purchase.setMedicine(medicine);
        purchase.setSupplier(supplier);
        purchase.setQuantity(purchaseDto.getQuantity());
        purchase.setTotalCost(purchaseDto.getTotalCost());
        purchase.setPurchaseDate(LocalDateTime.now());

        return purchaseRepository.save(purchase);
    }

    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }
}
