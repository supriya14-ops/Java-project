package com.medical.store.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medical.store.dto.MedicineDto;
import com.medical.store.model.Medicine;
import com.medical.store.model.Supplier;
import com.medical.store.repository.MedicineRepository;
import com.medical.store.repository.SupplierRepository;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Optional<Medicine> getMedicineById(Long id) {
        return medicineRepository.findById(id);
    }

    public Medicine saveMedicine(MedicineDto medicineDto) {
        Medicine medicine = new Medicine();
        if (medicineDto.getId() != null) {
            medicine = medicineRepository.findById(medicineDto.getId()).orElse(new Medicine());
        }

        medicine.setName(medicineDto.getName());
        medicine.setBatchNumber(medicineDto.getBatchNumber());
        medicine.setCategory(medicineDto.getCategory());
        medicine.setExpiryDate(medicineDto.getExpiryDate());
        medicine.setPrice(medicineDto.getPrice());
        medicine.setQuantity(medicineDto.getQuantity() != null ? medicineDto.getQuantity() : 0);

        if (medicineDto.getSupplierId() != null) {
            Optional<Supplier> supplier = supplierRepository.findById(medicineDto.getSupplierId());
            if (supplier.isPresent()) {
                medicine.setSupplier(supplier.get());
            }
        }

        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    // Check low stock
    public List<Medicine> getLowStockMedicines(int threshold) {
        return medicineRepository.findByQuantityLessThan(threshold);
    }

    // Check expired
    public List<Medicine> getExpiredMedicines() {
        return medicineRepository.findByExpiryDateBefore(java.time.LocalDate.now());
    }
}
