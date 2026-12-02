package com.vc.ecom2.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vc.ecom2.dto.CustomerDto;
import com.vc.ecom2.dto.OrderDto;
import com.vc.ecom2.service.CustomerService;
import com.vc.ecom2.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final OrderService orderService;

    //http://localhost:8080/api/customers
    // POST /api/customers
    @PostMapping // NEW RECORD INSERTION INTO DB
    public ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CustomerDto customerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(customerDto));
    }

    
    //http://localhost:8080/api/customers
    // GET /api/customers
    @GetMapping // only fetches data, no db updates
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    //http://localhost:8080/api/customers/1
    //http://localhost:8080/api/customers/2
    // GET /api/customers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // GET /api/customers/{id}/orders
    @GetMapping("/{id}/orders")
    public ResponseEntity<List<OrderDto>> getOrdersOfCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrdersByCustomerId(id));
    }

    // PUT /api/customers/{id}
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDto> updateCustomer(@PathVariable Long id,
                                                      @Valid @RequestBody CustomerDto customerDto) {
        return ResponseEntity.ok(customerService.updateCustomer(id, customerDto));
    }

    // DELETE /api/customers/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
