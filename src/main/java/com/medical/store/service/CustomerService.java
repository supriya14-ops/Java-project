package com.medical.store.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.medical.store.model.Customer;
import com.medical.store.model.Prescription;
import com.medical.store.repository.CustomerRepository;
import com.medical.store.repository.PrescriptionRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    private final Path fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();

    public CustomerService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public Customer saveCustomer(Customer customer) {
        // Check if customer exists by phone
        List<Customer> existing = customerRepository.findByPhoneNumber(customer.getPhoneNumber());
        if (!existing.isEmpty()) {
            Customer c = existing.get(0);
            c.setName(customer.getName()); // update name if needed
            c.setAddress(customer.getAddress());
            return customerRepository.save(c);
        }
        return customerRepository.save(customer);
    }

    public Customer getCustomerByPhone(String phone) {
        List<Customer> customers = customerRepository.findByPhoneNumber(phone);
        return customers.isEmpty() ? null : customers.get(0);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Prescription uploadPrescription(Long customerId, MultipartFile file) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        // Generate unique name
        String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;

        try {
            // Check if the file's name contains invalid characters
            if (fileName.contains("..")) {
                throw new RuntimeException("Sorry! Filename contains invalid path sequence " + fileName);
            }

            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Generate URL or store path. Storing relative path or file name.
            // Let's store the file name to be retrieved later.

            Prescription prescription = new Prescription();
            prescription.setCustomer(customer);
            prescription.setImagePath(uniqueFileName);
            prescription.setUploadDate(LocalDateTime.now());

            return prescriptionRepository.save(prescription);

        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + fileName + ". Please try again!", ex);
        }
    }

    public List<Prescription> getPrescriptionsByCustomer(Long customerId) {
        return prescriptionRepository.findByCustomerId(customerId);
    }
}
