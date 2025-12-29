package com.store.api.repositories;

import com.store.api.entities.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ProfileRepository - Data access layer for Profile entities
 */
@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {

    /**
     * Find a profile by user ID
     *
     * @param userId The user ID
     * @return Optional containing the profile if found
     */
    Optional<Profile> findByUserId(Long userId);

    /**
     * Check if a profile exists for a user
     *
     * @param userId The user ID
     * @return true if a profile exists for this user
     */
    boolean existsByUserId(Long userId);
}
