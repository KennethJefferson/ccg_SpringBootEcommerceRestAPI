package com.store.api.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cart Entity - Shopping cart (Aggregate Root)
 *
 * This is an aggregate root following DDD patterns:
 * - Cart items are modified only through the Cart
 * - Contains domain logic like getTotalPrice(), addItem(), clear()
 * - Uses UUID as identifier to support anonymous carts
 *
 * Relationships:
 * - One-to-One with User (cart may belong to a user, nullable for anonymous)
 * - One-to-Many with CartItem (cart contains multiple items)
 */
@Entity
@Table(name = "carts")
@Getter
@Setter
@NoArgsConstructor
public class Cart {

    @Id
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // One-to-Many relationship with CartItem (orphanRemoval ensures items are deleted when removed from list)
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CartItem> items = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Create a new cart with generated UUID
     */
    public static Cart create() {
        Cart cart = new Cart();
        cart.id = UUID.randomUUID();
        return cart;
    }

    /**
     * Create a new cart for a specific user
     */
    public static Cart createForUser(User user) {
        Cart cart = create();
        cart.setUser(user);
        return cart;
    }

    /**
     * Calculate the total price of all items in the cart
     * (Information Expert principle - domain logic in entity)
     */
    public BigDecimal getTotalPrice() {
        return items.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get the total number of items in the cart
     */
    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Check if the cart is empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Add a product to the cart or update quantity if already exists
     * (Aggregate Root pattern - children modified through parent)
     *
     * @param product  Product to add
     * @param quantity Quantity to add
     * @return The cart item (new or updated)
     */
    public CartItem addItem(Product product, int quantity) {
        // Check if product already in cart
        Optional<CartItem> existingItem = findItemByProduct(product);

        if (existingItem.isPresent()) {
            // Update quantity of existing item
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            return item;
        } else {
            // Create new cart item
            CartItem newItem = new CartItem();
            newItem.setCart(this);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            items.add(newItem);
            return newItem;
        }
    }

    /**
     * Update the quantity of an item in the cart
     *
     * @param product  Product to update
     * @param quantity New quantity
     * @throws IllegalArgumentException if product not in cart
     */
    public void updateItemQuantity(Product product, int quantity) {
        CartItem item = findItemByProduct(product)
                .orElseThrow(() -> new IllegalArgumentException("Product not in cart"));

        if (quantity <= 0) {
            removeItem(product);
        } else {
            item.setQuantity(quantity);
        }
    }

    /**
     * Remove an item from the cart
     *
     * @param product Product to remove
     */
    public void removeItem(Product product) {
        items.removeIf(item -> item.getProduct().getId().equals(product.getId()));
    }

    /**
     * Remove an item by its ID
     *
     * @param itemId Cart item ID to remove
     */
    public void removeItemById(Long itemId) {
        items.removeIf(item -> item.getId().equals(itemId));
    }

    /**
     * Clear all items from the cart
     */
    public void clear() {
        items.clear();
    }

    /**
     * Find a cart item by product
     */
    public Optional<CartItem> findItemByProduct(Product product) {
        return items.stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();
    }

    /**
     * Find a cart item by product ID
     */
    public Optional<CartItem> findItemByProductId(Long productId) {
        return items.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
    }

    /**
     * Check if cart contains a specific product
     */
    public boolean containsProduct(Product product) {
        return findItemByProduct(product).isPresent();
    }

    /**
     * Check if cart contains a specific product by ID
     */
    public boolean containsProductById(Long productId) {
        return findItemByProductId(productId).isPresent();
    }
}
