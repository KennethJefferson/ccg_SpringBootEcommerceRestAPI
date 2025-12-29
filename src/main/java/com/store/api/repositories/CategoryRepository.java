package com.store.api.repositories;

import com.store.api.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * CategoryRepository - Data access layer for Category entities
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Find a category by name
     *
     * @param name The category name
     * @return Optional containing the category if found
     */
    Optional<Category> findByName(String name);

    /**
     * Check if a category exists with the given name
     *
     * @param name The category name
     * @return true if a category with this name exists
     */
    boolean existsByName(String name);
}
