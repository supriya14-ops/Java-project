package com.medical.store.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class SaleDto {
    private Long customerId;

    private String customerName;
    private String customerMobile;

    @NotEmpty
    @Valid
    private List<SaleItemDto> items;
}
