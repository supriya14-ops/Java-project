package com.medical.store.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MedicineDto {
    private Long id;
    
    @NotBlank
    private String name;

    @NotBlank
    private String batchNumber;

    @NotBlank
    private String category;

    private LocalDate expiryDate;

    @Min(0)
    private Double price;

    @Min(0)
    private Integer quantity;
    
    // Optional: link to supplier by ID
    private Long supplierId;
}
