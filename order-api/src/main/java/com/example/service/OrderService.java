package com.example.service;

import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.OrderStatus;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.CustomerRepository;
import com.example.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    public Order createOrder(Long customerId, Order order) {
        log.info("Creating order for customerId={}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Customer not found: {}", customerId);
                    return new ResourceNotFoundException("Customer", "id", customerId);
                });

        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);

        Order saved = orderRepository.save(order);
        log.debug("Order created id={}", saved.getId());
        return saved;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        log.info("Fetching order id={}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Order not found: {}", id);
                    return new ResourceNotFoundException("Order", "id", id);
                });
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        log.info("Fetching orders with status={}", status);
        List<Order> result = orderRepository.findByStatus(status);
        log.debug("Found {} orders with status={}", result.size(), status);
        return result;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomer(Long customerId) {
        log.info("Fetching orders for customerId={}", customerId);
        return orderRepository.findByCustomerId(customerId);
    }

    // ── STATUS TRANSITION ────────────────────────────────────────────────────

    public Order updateOrderStatus(Long id, OrderStatus newStatus) {
        log.info("Updating status for order id={} to {}", id, newStatus);

        Order order = getOrderById(id);
        OrderStatus current = order.getStatus();

        if (!current.canTransitionTo(newStatus)) {
            log.warn("Invalid status transition: {} -> {} for order id={}", current, newStatus, id);
            throw new IllegalArgumentException(
                    String.format("Cannot transition order from %s to %s", current, newStatus));
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);
        log.debug("Order id={} status updated to {}", id, newStatus);
        return updated;
    }
}
