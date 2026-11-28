package com.vc.ecom2.service;

import java.util.List;

import com.vc.ecom2.dto.CustomerDto;

public interface CustomerService {

    CustomerDto createCustomer(CustomerDto customerDto);

    CustomerDto getCustomerById(Long customerId);

    List<CustomerDto> getAllCustomers();

    CustomerDto updateCustomer(Long customerId, CustomerDto customerDto);

    void deleteCustomer(Long customerId);
}
