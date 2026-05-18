package com.example.orderapi.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.orderapi.dto.CreateOrderRequest;
import com.example.orderapi.entity.Customer;
import com.example.orderapi.entity.CustomerOrder;
import com.example.orderapi.entity.OrderStatus;
import com.example.orderapi.exception.InvalidStatusTransitionException;
import com.example.orderapi.exception.ResourceNotFoundException;
import com.example.orderapi.repository.CustomerOrderRepository;

@Service
@Transactional
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final CustomerOrderRepository orderRepository;

	public OrderService(CustomerOrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	public CustomerOrder createOrder(CreateOrderRequest request) {
		log.info("Creating order for customer={} item={}", request.customerName(), request.itemName());
		Customer customer = new Customer(request.customerName().trim(), trimToNull(request.customerEmail()));
		CustomerOrder order = new CustomerOrder(customer, request.itemName().trim(), request.quantity(), OrderStatus.CREATED);
		log.debug("Saving new order with status CREATED");
		return orderRepository.save(order);
	}

	@Transactional(readOnly = true)
	public CustomerOrder findOrder(Long id) {
		log.info("Finding order id={}", id);
		return orderRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Order " + id + " not found"));
	}

	@Transactional(readOnly = true)
	public Page<CustomerOrder> findOrders(OrderStatus status, Pageable pageable) {
		log.info("Finding orders status={} page={} size={} sort={}", status, pageable.getPageNumber(),
				pageable.getPageSize(), pageable.getSort());
		if (status == null) {
			log.debug("Querying all orders");
			return orderRepository.findAll(pageable);
		}
		log.debug("Querying orders by status={}", status);
		return orderRepository.findByStatus(status, pageable);
	}

	public CustomerOrder updateStatus(Long id, OrderStatus requestedStatus) {
		log.info("Updating order id={} status={}", id, requestedStatus);
		CustomerOrder order = findOrder(id);
		OrderStatus current = order.getStatus();
		if (current == requestedStatus) {
			log.debug("Order id={} is already in status={}", id, requestedStatus);
			return order;
		}
		if (!current.canMoveTo(requestedStatus)) {
			throw new InvalidStatusTransitionException("Cannot update order from " + current + " to " + requestedStatus);
		}
		order.setStatus(requestedStatus);
		log.debug("Persisting order id={} with new status={}", id, requestedStatus);
		return orderRepository.save(order);
	}

	private String trimToNull(String value) {
		if (!StringUtils.hasText(value)) {
			return null;
		}
		return value.trim();
	}
}
