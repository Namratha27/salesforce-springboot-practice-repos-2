package com.example.productapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.productapi.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	Page<Product> findByStockQuantityLessThanEqual(Integer threshold, Pageable pageable);
}
