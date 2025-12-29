package com.store.api.repositories;

import com.store.api.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * CartItemRepository - Data access layer for CartItem entities
 *
 * Note: In aggregate root pattern, cart items should typically be
 * accessed through the Cart entity. This repository is provided
 * for specific query needs.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * Find all items in a cart
     *
     * @param cartId The cart UUID
     * @return List of cart items
     */
    List<CartItem> findByCartId(UUID cartId);

    /**
     * Find a cart item by cart ID and product ID
     *
     * @param cartId    The cart UUID
     * @param productId The product ID
     * @return Optional containing the cart item if found
     */
    Optional<CartItem> findByCartIdAndProductId(UUID cartId, Long productId);

    /**
     * Delete all items in a cart
     *
     * @param cartId The cart UUID
     */
    void deleteByCartId(UUID cartId);

    /**
     * Count items in a cart
     *
     * @param cartId The cart UUID
     * @return Number of items in the cart
     */
    long countByCartId(UUID cartId);
}
