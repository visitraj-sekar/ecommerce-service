package com.vc.ecom2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vc.ecom2.model.Customer;

/**
 * Data access for Customer.
 * JpaRepository already provides save, findById, findAll, deleteById, count, etc.
 * The methods below are "derived queries": Spring builds the SQL from the method name.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Used by the order flow: CustomerDto has no id, so an existing customer is found by email
    Optional<Customer> findByEmail(String email);

    // Duplicate checks before saving (email and phone number are unique columns)
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(Long phoneNumber);
}
