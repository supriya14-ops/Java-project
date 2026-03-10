package com.medical.store.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.medical.store.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    java.util.List<Customer> findByPhoneNumber(String phoneNumber);
}
