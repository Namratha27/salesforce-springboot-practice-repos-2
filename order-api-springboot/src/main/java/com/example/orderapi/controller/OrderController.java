package com.example.orderapi.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.orderapi.dto.CreateOrderRequest;
import com.example.orderapi.dto.UpdateOrderStatusRequest;
import com.example.orderapi.entity.CustomerOrder;
import com.example.orderapi.entity.OrderStatus;
import com.example.orderapi.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<CustomerOrder> createOrder(@Valid @RequestBody CreateOrderRequest request) {
		CustomerOrder created = orderService.createOrder(request);
		return ResponseEntity.created(URI.create("/orders/" + created.getId())).body(created);
	}

	@GetMapping("/{id}")
	public CustomerOrder getOrder(@PathVariable Long id) {
		return orderService.findOrder(id);
	}

	@GetMapping
	public Page<CustomerOrder> getOrders(@RequestParam(required = false) OrderStatus status,
			@PageableDefault(size = 20, sort = "id") Pageable pageable) {
		return orderService.findOrders(status, pageable);
	}

	@PutMapping("/{id}/status")
	public CustomerOrder updateOrderStatus(@PathVariable Long id,
			@Valid @RequestBody UpdateOrderStatusRequest request) {
		return orderService.updateStatus(id, request.status());
	}
}
