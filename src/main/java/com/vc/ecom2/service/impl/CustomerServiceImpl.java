package com.vc.ecom2.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vc.ecom2.dto.CustomerDto;
import com.vc.ecom2.exception.DuplicateResourceException;
import com.vc.ecom2.exception.ResourceNotFoundException;
import com.vc.ecom2.mapper.CustomerMapper;
import com.vc.ecom2.model.Customer;
import com.vc.ecom2.repository.CustomerRepository;
import com.vc.ecom2.repository.OrderRepository;
import com.vc.ecom2.service.CustomerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor   // Lombok: constructor injection for the final fields
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CustomerMapper customerMapper;

    @Override
    public CustomerDto createCustomer(CustomerDto customerDto) {
        if (customerRepository.existsByEmail(customerDto.getEmail())) {
            throw new DuplicateResourceException("Customer already exists with email: " + customerDto.getEmail());
        }
        if (customerRepository.existsByPhoneNumber(customerDto.getPhoneNumber())) {
            throw new DuplicateResourceException("Customer already exists with phone number: " + customerDto.getPhoneNumber());
        }

        Customer customer = customerMapper.toEntity(customerDto);
        Customer saved = customerRepository.save(customer);

        // Customer.orders has no cascade, so any orders sent with the customer are saved here
        if (!saved.getOrders().isEmpty()) {
            orderRepository.saveAll(saved.getOrders());
        }
        return customerMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long customerId) {
        return customerMapper.toDto(findCustomer(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        return customerMapper.toDtoList(customerRepository.findAll());
    }

    @Override
    public CustomerDto updateCustomer(Long customerId, CustomerDto customerDto) {
        Customer customer = findCustomer(customerId);

        // Only check for duplicates when the value actually changes
        if (customerDto.getEmail() != null
                && !customerDto.getEmail().equalsIgnoreCase(customer.getEmail())
                && customerRepository.existsByEmail(customerDto.getEmail())) {
            throw new DuplicateResourceException("Customer already exists with email: " + customerDto.getEmail());
        }
        if (customerDto.getPhoneNumber() != null
                && !customerDto.getPhoneNumber().equals(customer.getPhoneNumber())
                && customerRepository.existsByPhoneNumber(customerDto.getPhoneNumber())) {
            throw new DuplicateResourceException("Customer already exists with phone number: " + customerDto.getPhoneNumber());
        }

        customerMapper.updateEntityFromDto(customerDto, customer);
        return customerMapper.toDto(customerRepository.save(customer));
    }

    @Override
    public void deleteCustomer(Long customerId) {
        // orphanRemoval = true on Customer.orders, so the customer's orders are deleted too
        customerRepository.delete(findCustomer(customerId));
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }
}
