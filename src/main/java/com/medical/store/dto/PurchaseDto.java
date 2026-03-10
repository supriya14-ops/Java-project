package com.medical.store.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PurchaseDto {
    @NotNull
    private Long medicineId;

    private Long supplierId;

    @jakarta.validation.constraints.NotEmpty
    private String supplierName;

    @Min(1)
    private Integer quantity;

    @Min(0)
    private Double totalCost;

    private String billImage;
}
