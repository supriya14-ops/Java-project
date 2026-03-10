package com.medical.store.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SaleItemDto {
    @NotNull
    private Long medicineId;

    @Min(1)
    private Integer quantity;
}
