package com.store.api.entities;

/**
 * Enum representing the possible states of an order.
 * Orders transition through these states during the checkout and fulfillment process.
 *
 * Note: This enum mirrors Order.OrderStatus inner enum for compatibility.
 * The inner enum in Order entity is used directly in most places.
 */
public enum OrderStatus {
    /**
     * Order has been created but payment not yet processed
     */
    PENDING,

    /**
     * Payment has been successfully processed
     */
    PAID,

    /**
     * Order is being prepared/processed
     */
    PROCESSING,

    /**
     * Order has been shipped
     */
    SHIPPED,

    /**
     * Order has been delivered
     */
    DELIVERED,

    /**
     * Payment processing failed
     */
    FAILED,

    /**
     * Order has been cancelled by user or system
     */
    CANCELLED
}
