package com.store.api.repositories;

import com.store.api.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * OrderItemRepository - Data access layer for OrderItem entities
 *
 * Note: In aggregate root pattern, order items should typically be
 * accessed through the Order entity. This repository is provided
 * for specific query needs.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Find all items in an order
     *
     * @param orderId The order ID
     * @return List of order items
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * Find all order items for a specific product
     * Useful for analytics or when checking product usage
     *
     * @param productId The product ID
     * @return List of order items containing this product
     */
    List<OrderItem> findByProductId(Long productId);

    /**
     * Count items in an order
     *
     * @param orderId The order ID
     * @return Number of items in the order
     */
    long countByOrderId(Long orderId);
}
