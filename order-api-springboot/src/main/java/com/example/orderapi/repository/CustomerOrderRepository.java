package com.example.orderapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.orderapi.entity.CustomerOrder;
import com.example.orderapi.entity.OrderStatus;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

	Page<CustomerOrder> findByStatus(OrderStatus status, Pageable pageable);
}
