package com.store.api.repositories;

import com.store.api.entities.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * CartRepository - Data access layer for Cart entities
 *
 * Cart uses UUID as primary key to support anonymous cart creation.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {

    /**
     * Find a cart by user ID
     *
     * @param userId The user ID
     * @return Optional containing the cart if found
     */
    Optional<Cart> findByUserId(Long userId);

    /**
     * Find a cart by ID with items eagerly loaded
     *
     * @param id The cart UUID
     * @return Optional containing the cart with items
     */
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items i LEFT JOIN FETCH i.product WHERE c.id = :id")
    Optional<Cart> findByIdWithItems(@Param("id") UUID id);

    /**
     * Find a cart by user ID with items eagerly loaded
     *
     * @param userId The user ID
     * @return Optional containing the cart with items
     */
    @Query("SELECT c FROM Cart c LEFT JOIN FETCH c.items i LEFT JOIN FETCH i.product WHERE c.user.id = :userId")
    Optional<Cart> findByUserIdWithItems(@Param("userId") Long userId);

    /**
     * Check if a cart exists for a user
     *
     * @param userId The user ID
     * @return true if a cart exists for this user
     */
    boolean existsByUserId(Long userId);
}
