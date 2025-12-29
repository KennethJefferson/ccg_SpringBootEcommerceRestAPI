package com.store.api.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity - Customer order (Aggregate Root)
 *
 * This is an aggregate root following DDD patterns:
 * - Order items are modified only through the Order
 * - Contains domain logic for order management
 * - Stores snapshot of product info at time of purchase
 *
 * As explained in lesson 77 (Refactoring Towards an Object-Oriented Design):
 * The checkout controller was doing too much. Domain logic belongs here.
 *
 * Relationships:
 * - Many-to-One with User (order belongs to one user)
 * - Many-to-One with Address (shipping and billing addresses)
 * - One-to-Many with OrderItem (order contains multiple items)
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_address_id")
    private Address shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billing_address_id")
    private Address billingAddress;

    @Column(name = "stripe_payment_intent_id")
    private String stripePaymentIntentId;

    @Column(name = "stripe_checkout_session_id")
    private String stripeCheckoutSessionId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    // One-to-Many relationship with OrderItem
    // Lesson 74: "To save children, set cascade to cascade type persist."
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItem> items = new ArrayList<>();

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
     * Create a new order for a user
     */
    public static Order createForUser(User user) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);
        return order;
    }

    /**
     * Create an order from a shopping cart.
     * Lesson 77: Domain logic extracted from controller.
     *
     * @param cart     The shopping cart to convert
     * @param customer The user placing the order
     * @return A new Order containing items from the cart
     */
    public static Order fromCart(Cart cart, User customer) {
        Order order = new Order();
        order.setUser(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(cart.getTotalPrice());

        for (CartItem cartItem : cart.getItems()) {
            order.addItemFromCartItem(cartItem);
        }

        return order;
    }

    /**
     * Add an item to the order
     * (Aggregate Root pattern - children modified through parent)
     *
     * @param product  Product being ordered
     * @param quantity Quantity ordered
     * @return The created order item
     */
    public OrderItem addItem(Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.setOrder(this);
        item.setProduct(product);
        item.setProductName(product.getName());
        item.setProductPrice(product.getPrice());
        item.setQuantity(quantity);
        item.calculateSubtotal();
        items.add(item);
        recalculateTotal();
        return item;
    }

    /**
     * Add an item from a cart item.
     * Lesson 77: Convert cart items to order items.
     *
     * @param cartItem The cart item to convert
     * @return The created order item
     */
    public OrderItem addItemFromCartItem(CartItem cartItem) {
        return addItem(cartItem.getProduct(), cartItem.getQuantity());
    }

    /**
     * Remove an item from the order
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        recalculateTotal();
    }

    /**
     * Recalculate the total amount from all items
     */
    public void recalculateTotal() {
        this.totalAmount = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get the total number of items in the order
     */
    public int getTotalItems() {
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    /**
     * Check if order is empty.
     * Lesson 78: Information expert principle - ask the object.
     *
     * @return true if the order has no items
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Check if order can be cancelled
     */
    public boolean canBeCancelled() {
        return status == OrderStatus.PENDING || status == OrderStatus.PAID;
    }

    /**
     * Cancel the order
     */
    public void cancel() {
        if (!canBeCancelled()) {
            throw new IllegalStateException("Order cannot be cancelled in current status: " + status);
        }
        this.status = OrderStatus.CANCELLED;
    }

    /**
     * Mark order as paid
     */
    public void markAsPaid() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Order must be pending to mark as paid");
        }
        this.status = OrderStatus.PAID;
    }

    /**
     * Mark order as processing
     */
    public void markAsProcessing() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Order must be paid to mark as processing");
        }
        this.status = OrderStatus.PROCESSING;
    }

    /**
     * Mark order as shipped
     */
    public void markAsShipped() {
        if (status != OrderStatus.PROCESSING) {
            throw new IllegalStateException("Order must be processing to mark as shipped");
        }
        this.status = OrderStatus.SHIPPED;
    }

    /**
     * Mark order as delivered
     */
    public void markAsDelivered() {
        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order must be shipped to mark as delivered");
        }
        this.status = OrderStatus.DELIVERED;
    }

    /**
     * Check if order belongs to a specific user
     */
    public boolean belongsToUser(Long userId) {
        return user != null && user.getId().equals(userId);
    }

    /**
     * Check if this order was placed by a specific user.
     * Lesson 80: Information expert principle - ask the order.
     *
     * @param customer The user to check
     * @return true if this order was placed by the specified user
     */
    public boolean isPlacedBy(User customer) {
        if (this.user == null || customer == null) {
            return false;
        }
        return this.user.equals(customer);
    }
}
