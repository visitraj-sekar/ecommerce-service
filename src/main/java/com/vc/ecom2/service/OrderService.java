package com.vc.ecom2.service;

import java.util.List;

import com.vc.ecom2.constants.OrderStatus;
import com.vc.ecom2.dto.OrderDto;

public interface OrderService {

    OrderDto createOrder(OrderDto orderDto);

    OrderDto getOrderById(Long orderId);

    List<OrderDto> getAllOrders();

    List<OrderDto> getOrdersByCustomerId(Long customerId);

    List<OrderDto> getOrdersByStatus(OrderStatus orderStatus);

    OrderDto updateOrder(Long orderId, OrderDto orderDto);

    void deleteOrder(Long orderId);
}
