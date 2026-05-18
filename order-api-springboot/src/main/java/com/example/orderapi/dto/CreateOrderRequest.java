package com.example.orderapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
		@NotBlank(message = "customerName is required") String customerName,
		@Email(message = "customerEmail must be valid") String customerEmail,
		@NotBlank(message = "itemName is required") String itemName,
		@NotNull(message = "quantity is required") @Min(value = 1, message = "quantity must be at least 1") Integer quantity) {
}
