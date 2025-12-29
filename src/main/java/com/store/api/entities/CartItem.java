package com.store.api.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CartItem Entity - Represents an item in a shopping cart
 *
 * This entity is part of the Cart aggregate:
 * - Modified only through Cart (aggregate root)
 * - Contains domain logic like getTotalPrice()
 *
 * Relationships:
 * - Many-to-One with Cart (item belongs to one cart)
 * - Many-to-One with Product (item references one product)
 */
@Entity
@Table(name = "cart_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "product_id"}))
@Getter
@Setter
@NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Calculate the total price for this cart item (price * quantity)
     * (Information Expert principle - domain logic in entity)
     */
    public BigDecimal getTotalPrice() {
        if (product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Get the unit price from the product
     */
    public BigDecimal getUnitPrice() {
        if (product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice();
    }

    /**
     * Get the product name
     */
    public String getProductName() {
        return product != null ? product.getName() : "";
    }

    /**
     * Check if the requested quantity is available in stock
     */
    public boolean isQuantityAvailable() {
        return product != null && product.getStockQuantity() >= quantity;
    }

    /**
     * Increment quantity by one
     */
    public void incrementQuantity() {
        this.quantity++;
    }

    /**
     * Decrement quantity by one (minimum 1)
     */
    public void decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
        }
    }
}
