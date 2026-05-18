package com.example.repository;

import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Derived query – filter by status enum
    List<Order> findByStatus(OrderStatus status);

    // Derived query – orders for a specific customer
    List<Order> findByCustomerId(Long customerId);

    // JPQL – orders with amount above threshold
    @Query("SELECT o FROM Order o WHERE o.totalAmount >= :minAmount ORDER BY o.createdAt DESC")
    List<Order> findHighValueOrders(@Param("minAmount") Double minAmount);
}
