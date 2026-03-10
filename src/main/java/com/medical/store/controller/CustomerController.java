package com.medical.store.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.medical.store.model.Customer;
import com.medical.store.model.Prescription;
import com.medical.store.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public Customer createCustomer(@RequestBody Customer customer) {
        return customerService.saveCustomer(customer);
    }

    @GetMapping
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{phone}")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public ResponseEntity<Customer> getCustomerByPhone(@PathVariable String phone) {
        Customer customer = customerService.getCustomerByPhone(phone);
        if (customer != null) {
            return ResponseEntity.ok(customer);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{customerId}/prescriptions")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public Prescription uploadPrescription(@PathVariable Long customerId, @RequestParam("file") MultipartFile file) {
        return customerService.uploadPrescription(customerId, file);
    }

    @GetMapping("/{customerId}/prescriptions")
    @PreAuthorize("hasRole('PHARMACIST') or hasRole('ADMIN')")
    public List<Prescription> getCustomerPrescriptions(@PathVariable Long customerId) {
        return customerService.getPrescriptionsByCustomer(customerId);
    }
}
