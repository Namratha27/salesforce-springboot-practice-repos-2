package com.example.entity;

public enum OrderStatus {
    CREATED,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /**
     * Validates allowed status transitions to prevent illegal state changes.
     *
     * Valid transitions:
     *   CREATED  → SHIPPED | CANCELLED
     *   SHIPPED  → DELIVERED | CANCELLED
     *   DELIVERED → (terminal – no transitions allowed)
     *   CANCELLED → (terminal – no transitions allowed)
     */
    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case CREATED   -> next == SHIPPED || next == CANCELLED;
            case SHIPPED   -> next == DELIVERED || next == CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
