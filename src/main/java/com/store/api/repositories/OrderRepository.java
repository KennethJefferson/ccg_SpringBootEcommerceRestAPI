package com.store.api.repositories;

import com.store.api.entities.Order;
import com.store.api.entities.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * OrderRepository - Data access layer for Order entities
 *
 * Provides methods for:
 * - Finding orders by user
 * - Finding orders by status
 * - Finding orders by Stripe session/payment IDs
 * - Pagination support for all list operations
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find all orders for a specific user
     *
     * @param userId The user ID
     * @return List of orders belonging to the user
     */
    List<Order> findByUserId(Long userId);

    /**
     * Find all orders for a user with pagination
     *
     * @param userId   The user ID
     * @param pageable Pagination parameters
     * @return Page of orders
     */
    Page<Order> findByUserId(Long userId, Pageable pageable);

    /**
     * Find orders by user ID ordered by creation date (newest first)
     *
     * @param userId The user ID
     * @return List of orders sorted by creation date descending
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Find orders by user ID ordered by creation date (newest first) with pagination
     *
     * @param userId   The user ID
     * @param pageable Pagination parameters
     * @return Page of orders sorted by creation date
     */
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * Find an order by ID with items eagerly loaded
     *
     * @param id The order ID
     * @return Optional containing the order with items
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    /**
     * Find orders by status
     *
     * @param status The order status
     * @return List of orders with the given status
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Find orders by status with pagination
     *
     * @param status   The order status
     * @param pageable Pagination parameters
     * @return Page of orders with the given status
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Find orders by status ordered by creation date (newest first)
     *
     * @param status The order status
     * @return List of orders sorted by creation date descending
     */
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    /**
     * Find orders by user ID and status ordered by creation date (newest first)
     *
     * @param userId The user ID
     * @param status The order status
     * @return List of orders matching both criteria
     */
    List<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status);

    /**
     * Find order by Stripe checkout session ID
     *
     * @param sessionId The Stripe checkout session ID
     * @return Optional containing the order if found
     */
    Optional<Order> findByStripeCheckoutSessionId(String sessionId);

    /**
     * Find order by Stripe payment intent ID
     *
     * @param paymentIntentId The Stripe payment intent ID
     * @return Optional containing the order if found
     */
    Optional<Order> findByStripePaymentIntentId(String paymentIntentId);

    /**
     * Count orders by status
     *
     * @param status The order status
     * @return Number of orders with the given status
     */
    long countByStatus(OrderStatus status);

    /**
     * Count orders for a user
     *
     * @param userId The user ID
     * @return Number of orders for the user
     */
    long countByUserId(Long userId);

    /**
     * Check if an order exists for a user
     *
     * @param orderId The order ID
     * @param userId  The user ID
     * @return true if order exists and belongs to user
     */
    boolean existsByIdAndUserId(Long orderId, Long userId);
}
