package com.medical.store.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.medical.store.model.Medicine;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByNameContainingIgnoreCase(String name);

    List<Medicine> findByExpiryDateBefore(LocalDate date);

    List<Medicine> findByQuantityLessThan(Integer quantity);
}
