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

import com.medical.store.dto.PurchaseDto;
import com.medical.store.model.Purchase;
import com.medical.store.service.PurchaseService;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @PostMapping(consumes = { "multipart/form-data" })
    @PreAuthorize("hasRole('ADMIN')")
    public Purchase createPurchase(
            @org.springframework.web.bind.annotation.RequestPart("purchase") String purchaseDtoStr,
            @org.springframework.web.bind.annotation.RequestPart(name = "file", required = false) org.springframework.web.multipart.MultipartFile file)
            throws Exception {

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        PurchaseDto purchaseDto = mapper.readValue(purchaseDtoStr, PurchaseDto.class);

        if (file != null && !file.isEmpty()) {
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            java.io.File directory = new java.io.File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String filePath = uploadDir + fileName;
            file.transferTo(new java.io.File(filePath));
            purchaseDto.setBillImage(filePath);
        }

        return purchaseService.createPurchase(purchaseDto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }
}
