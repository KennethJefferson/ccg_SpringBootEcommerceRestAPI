package com.store.api.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OrderItem Entity - Represents an item in an order
 *
 * This entity is part of the Order aggregate:
 * - Modified only through Order (aggregate root)
 * - Stores snapshot of product info at time of purchase
 * - Product reference can become null if product is deleted
 *
 * Relationships:
 * - Many-to-One with Order (item belongs to one order)
 * - Many-to-One with Product (item references one product, nullable)
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Product reference - can be null if product is deleted
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    // Snapshot of product name at time of purchase
    @Column(name = "product_name", nullable = false)
    private String productName;

    // Snapshot of product price at time of purchase
    @Column(name = "product_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal productPrice;

    @Column(nullable = false)
    private Integer quantity;

    // Calculated field: productPrice * quantity
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        calculateSubtotal();
    }

    /**
     * Calculate the subtotal (price * quantity)
     * Called automatically before persist and when quantity changes
     */
    public void calculateSubtotal() {
        if (productPrice != null && quantity != null) {
            this.subtotal = productPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            this.subtotal = BigDecimal.ZERO;
        }
    }

    /**
     * Set quantity and recalculate subtotal
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    /**
     * Set product price and recalculate subtotal
     */
    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
        calculateSubtotal();
    }

    /**
     * Get the unit price (same as product price for clarity)
     */
    public BigDecimal getUnitPrice() {
        return productPrice;
    }

    /**
     * Check if the original product still exists
     */
    public boolean hasProduct() {
        return product != null;
    }

    /**
     * Get product ID if product exists, null otherwise
     */
    public Long getProductId() {
        return product != null ? product.getId() : null;
    }
}
