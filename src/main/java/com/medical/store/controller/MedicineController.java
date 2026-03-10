package com.medical.store.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.medical.store.dto.MedicineDto;
import com.medical.store.model.Medicine;
import com.medical.store.service.MedicineService;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public List<Medicine> getAllMedicines() {
        return medicineService.getAllMedicines();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable Long id) {
        return medicineService.getMedicineById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public Medicine createMedicine(@Valid @RequestBody MedicineDto medicineDto) {
        return medicineService.saveMedicine(medicineDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public ResponseEntity<Medicine> updateMedicine(@PathVariable Long id, @Valid @RequestBody MedicineDto medicineDto) {
        if (!medicineService.getMedicineById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        medicineDto.setId(id);
        return ResponseEntity.ok(medicineService.saveMedicine(medicineDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteMedicine(@PathVariable Long id) {
        if (!medicineService.getMedicineById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        medicineService.deleteMedicine(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public List<Medicine> getLowStockMedicines(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "10") int threshold) {
        return medicineService.getLowStockMedicines(threshold);
    }

    @GetMapping("/expired")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public List<Medicine> getExpiredMedicines() {
        return medicineService.getExpiredMedicines();
    }
}
