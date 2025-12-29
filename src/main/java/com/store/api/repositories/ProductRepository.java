package com.store.api.repositories;

import com.store.api.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ProductRepository - Data access layer for Product entities
 *
 * As shown in lesson 22 - we use @EntityGraph to optimize queries
 * and avoid the N+1 problem when fetching products with categories.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find product by ID with category eagerly loaded.
     * Uses EntityGraph to avoid N+1 problem.
     */
    @Override
    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findById(Long id);

    /**
     * Find all products by category ID
     * Uses EntityGraph to include category in single query.
     *
     * @param categoryId The category ID
     * @return List of products in the category
     */
    @EntityGraph(attributePaths = {"category"})
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Find all products by category ID with pagination
     *
     * @param categoryId The category ID
     * @param pageable   Pagination parameters
     * @return Page of products in the category
     */
    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Find all active products
     *
     * @return List of active products
     */
    @EntityGraph(attributePaths = {"category"})
    List<Product> findByIsActiveTrue();

    /**
     * Find all active products with pagination
     *
     * @param pageable Pagination parameters
     * @return Page of active products
     */
    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Find active products by category
     *
     * @param categoryId The category ID
     * @return List of active products in the category
     */
    @EntityGraph(attributePaths = {"category"})
    List<Product> findByCategoryIdAndIsActiveTrue(Long categoryId);

    /**
     * Find all products with category included.
     * As shown in lesson 22 - uses JOIN FETCH to avoid multiple queries.
     *
     * @return List of all products with their categories
     */
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category")
    List<Product> findAllWithCategory();

    /**
     * Search products by name (case-insensitive, partial match)
     *
     * @param name     The name to search for
     * @param pageable Pagination parameters
     * @return Page of matching products
     */
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Product> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Find products with low stock
     *
     * @param threshold Stock quantity threshold
     * @return List of products with stock below threshold
     */
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= :threshold AND p.isActive = true")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    /**
     * Check if a product exists with the given name
     *
     * @param name The product name
     * @return true if a product with this name exists
     */
    boolean existsByName(String name);
}
