package com.vc.ecom2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vc.ecom2.constants.OrderStatus;
import com.vc.ecom2.model.Order;

/**
 * Data access for Order.
 * JpaRepository already provides save, findById, findAll, deleteById, count, etc.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // All orders of one customer ("Customer_CustomerId" = order.customer.customerId)
    List<Order> findByCustomer_CustomerId(Long customerId);

    // All orders with a given status, e.g. PENDING
    List<Order> findByOrderStatus(OrderStatus orderStatus);
}
