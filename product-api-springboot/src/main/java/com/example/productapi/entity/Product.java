package com.example.productapi.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Product {

	private Long id;

	@NotBlank(message = "name is required")
	private String name;

	@NotBlank(message = "sku is required")
	private String sku;

	@NotNull(message = "stockQuantity is required")
	@Min(value = 0, message = "stockQuantity must be zero or greater")
	private Integer stockQuantity;

	@NotNull(message = "price is required")
	@DecimalMin(value = "0.0", inclusive = true, message = "price must be zero or greater")
	private BigDecimal price;

	public Product() {
	}

	public Product(String name, String sku, Integer stockQuantity, BigDecimal price) {
		this.name = name;
		this.sku = sku;
		this.stockQuantity = stockQuantity;
		this.price = price;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public Integer getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(Integer stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}
}
