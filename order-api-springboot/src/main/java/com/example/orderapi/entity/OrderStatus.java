package com.example.orderapi.entity;

public enum OrderStatus {
	CREATED,
	SHIPPED,
	DELIVERED;

	public boolean canMoveTo(OrderStatus next) {
		return switch (this) {
			case CREATED -> next == SHIPPED;
			case SHIPPED -> next == DELIVERED;
			case DELIVERED -> false;
		};
	}
}
