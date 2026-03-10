package com.medical.store.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medical.store.dto.SaleDto;
import com.medical.store.dto.SaleItemDto;
import com.medical.store.model.Customer;
import com.medical.store.model.Medicine;
import com.medical.store.model.Sale;
import com.medical.store.model.SaleItem;
import com.medical.store.repository.CustomerRepository;
import com.medical.store.repository.MedicineRepository;
import com.medical.store.repository.SaleRepository;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public Sale createSale(SaleDto saleDto) {
        Sale sale = new Sale();
        sale.setSaleDate(LocalDateTime.now());

        if (saleDto.getCustomerId() != null) {
            Customer customer = customerRepository.findById(saleDto.getCustomerId())
                    .orElse(null);
            sale.setCustomer(customer);
        } else if (saleDto.getCustomerMobile() != null && !saleDto.getCustomerMobile().isEmpty()) {
            // Find or Create Customer
            java.util.List<Customer> existingCustomers = customerRepository
                    .findByPhoneNumber(saleDto.getCustomerMobile());

            Customer customer;
            if (!existingCustomers.isEmpty()) {
                customer = existingCustomers.get(0); // Use the first one found
            } else {
                Customer newCustomer = new Customer();
                newCustomer.setName(saleDto.getCustomerName());
                newCustomer.setPhoneNumber(saleDto.getCustomerMobile());
                customer = customerRepository.save(newCustomer);
            }
            sale.setCustomer(customer);
        }

        List<SaleItem> saleItems = new ArrayList<>();
        double total = 0;

        for (SaleItemDto itemDto : saleDto.getItems()) {
            Medicine medicine = medicineRepository.findById(itemDto.getMedicineId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + itemDto.getMedicineId()));

            if (medicine.getQuantity() < itemDto.getQuantity()) {
                throw new RuntimeException("Insufficient stock for medicine: " + medicine.getName());
            }

            // Deduct stock
            medicine.setQuantity(medicine.getQuantity() - itemDto.getQuantity());
            medicineRepository.save(medicine);

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setMedicine(medicine);
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(medicine.getPrice());
            item.setSubTotal(medicine.getPrice() * itemDto.getQuantity());

            saleItems.add(item);
            total += item.getSubTotal();
        }

        sale.setItems(saleItems);

        // Calculate GST (assuming 18% generic for now)
        double gstRate = 0.18;
        double gstAmount = total * gstRate;
        double grandTotal = total + gstAmount;

        sale.setGstAmount(gstAmount);
        sale.setTotalAmount(grandTotal);

        return saleRepository.save(sale);
    }

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    public List<Sale> getSalesByDate(LocalDateTime start, LocalDateTime end) {
        return saleRepository.findBySaleDateBetween(start, end);
    }
}
