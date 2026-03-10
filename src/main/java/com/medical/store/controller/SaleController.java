package com.medical.store.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.medical.store.dto.SaleDto;
import com.medical.store.model.Sale;
import com.medical.store.service.SaleService;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @PostMapping
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public Sale createSale(@Valid @RequestBody SaleDto saleDto) {
        return saleService.createSale(saleDto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Sale> getAllSales() {
        return saleService.getAllSales();
    }

    @GetMapping("/report")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PHARMACIST')")
    public List<Sale> getSalesReport(@org.springframework.web.bind.annotation.RequestParam String startDate,
            @org.springframework.web.bind.annotation.RequestParam String endDate) {
        // Format: yyyy-MM-dd HH:mm:ss OR just standard ISO if possible.
        // For simplicity, let's assume yyyy-MM-dd and convert to start/end of day.
        java.time.LocalDate start = java.time.LocalDate.parse(startDate);
        java.time.LocalDate end = java.time.LocalDate.parse(endDate);

        return saleService.getSalesByDate(start.atStartOfDay(), end.atTime(java.time.LocalTime.MAX));
    }
}
