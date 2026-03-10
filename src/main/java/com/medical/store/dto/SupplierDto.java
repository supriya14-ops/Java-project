package com.medical.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SupplierDto {
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String contactNumber;

    @Email
    private String email;

    private String address;
}
