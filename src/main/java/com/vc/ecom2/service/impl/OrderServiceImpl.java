package com.vc.ecom2.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vc.ecom2.constants.OrderStatus;
import com.vc.ecom2.dto.CustomerDto;
import com.vc.ecom2.dto.OrderDto;
import com.vc.ecom2.exception.DuplicateResourceException;
import com.vc.ecom2.exception.ResourceNotFoundException;
import com.vc.ecom2.mapper.CustomerMapper;
import com.vc.ecom2.mapper.OrderMapper;
import com.vc.ecom2.model.Customer;
import com.vc.ecom2.model.Order;
import com.vc.ecom2.repository.CustomerRepository;
import com.vc.ecom2.repository.OrderRepository;
import com.vc.ecom2.service.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderMapper orderMapper;
    private final CustomerMapper customerMapper;

    /**
     * The order's customer is matched by email:
     * - existing customer -> the order is attached to it
     * - new email         -> a new customer is created first
     */
    @Override
    public OrderDto createOrder(OrderDto orderDto) {
        Customer customer = findOrCreateCustomer(orderDto.getCustomer());

        Order order = orderMapper.toEntity(orderDto);
        order.setCustomer(customer);   // replace the unsaved Customer built by the mapper
        customer.getOrders().add(order);

        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId) {
        return orderMapper.toDto(findOrder(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderMapper.toDtoList(orderRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return orderMapper.toDtoList(orderRepository.findByCustomer_CustomerId(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByStatus(OrderStatus orderStatus) {
        return orderMapper.toDtoList(orderRepository.findByOrderStatus(orderStatus));
    }

    /** Updates description and status. The order's customer and date are not changed. */
    @Override
    public OrderDto updateOrder(Long orderId, OrderDto orderDto) {
        Order order = findOrder(orderId);
        orderMapper.updateEntityFromDto(orderDto, order);
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    public void deleteOrder(Long orderId) {
        Order order = findOrder(orderId);
        // Remove it from the customer's list too, so the two sides stay in sync
        order.getCustomer().getOrders().remove(order);
        orderRepository.delete(order);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    }

    private Customer findOrCreateCustomer(CustomerDto customerDto) {
        return customerRepository.findByEmail(customerDto.getEmail())
                .orElseGet(() -> {
                    if (customerRepository.existsByPhoneNumber(customerDto.getPhoneNumber())) {
                        throw new DuplicateResourceException(
                                "Phone number " + customerDto.getPhoneNumber() + " belongs to another customer");
                    }
                    return customerRepository.save(customerMapper.toEntityWithoutOrders(customerDto));
                });
    }
}
