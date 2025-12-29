package com.store.api.repositories;

import com.store.api.entities.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * AddressRepository - Data access layer for Address entities
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    /**
     * Find all addresses for a specific user
     *
     * @param userId The user ID
     * @return List of addresses belonging to the user
     */
    List<Address> findByUserId(Long userId);

    /**
     * Find the default address for a user
     *
     * @param userId The user ID
     * @return Optional containing the default address if set
     */
    Optional<Address> findByUserIdAndIsDefaultTrue(Long userId);

    /**
     * Find addresses by user ID and address type
     *
     * @param userId      The user ID
     * @param addressType The type of address (SHIPPING, BILLING, BOTH)
     * @return List of matching addresses
     */
    List<Address> findByUserIdAndAddressType(Long userId, Address.AddressType addressType);
}
