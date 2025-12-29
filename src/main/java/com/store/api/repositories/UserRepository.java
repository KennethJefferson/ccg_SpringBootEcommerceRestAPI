package com.store.api.repositories;

import com.store.api.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository - Data access layer for User entities
 *
 * Extends JpaRepository to provide CRUD operations and custom query methods.
 * Spring Data JPA automatically implements these methods at runtime.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address
     *
     * @param email The email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists with the given email
     *
     * @param email The email to check
     * @return true if a user with this email exists
     */
    boolean existsByEmail(String email);
}
