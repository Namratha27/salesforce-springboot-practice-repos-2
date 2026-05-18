package com.example.controller;

import com.example.dto.UpdateOrderStatusRequest;
import com.example.entity.Order;
import com.example.entity.OrderStatus;
import com.example.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /orders?customerId=1
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestParam Long customerId,
            @Valid @RequestBody Order order) {

        log.info("POST /orders customerId={}", customerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(customerId, order));
    }

    // GET /orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        log.info("GET /orders/{}", id);
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // GET /orders  OR  GET /orders?status=SHIPPED
    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
            @RequestParam(required = false) String status) {

        log.info("GET /orders status={}", status);

        if (status != null && !status.isBlank()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                return ResponseEntity.ok(orderService.getOrdersByStatus(orderStatus));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status value: " + status +
                        ". Valid values: CREATED, SHIPPED, DELIVERED, CANCELLED");
            }
        }

        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // GET /orders/customer/{customerId}
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable Long customerId) {
        log.info("GET /orders/customer/{}", customerId);
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
    }

    // PUT /orders/{id}/status
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        log.info("PUT /orders/{}/status -> {}", id, request.getStatus());
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.getStatus()));
    }
}
