package com.store.api.entities;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * User Entity - Represents a user in the system
 *
 * As explained in lesson 80 (Getting a Single Order):
 * "To compare two user objects we have to implement the equals and hash code methods.
 * Now implementing these methods is pretty straightforward and repetitive so instead
 * of manually implementing these methods here we are going to apply another Lombok
 * annotation. So on the user class we apply equals and hash code and here we set
 * only explicitly included to true and then we specify what fields should be used
 * for comparing user objects. In our case that is the id field."
 *
 * Relationships:
 * - One-to-One with Profile (user has one profile)
 * - One-to-Many with Address (user can have multiple addresses)
 * - One-to-One with Cart (user has one cart)
 * - One-to-Many with Order (user can have multiple orders)
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // One-to-One relationship with Profile
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Profile profile;

    // One-to-Many relationship with Address
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Address> addresses = new ArrayList<>();

    // One-to-One relationship with Cart (optional - cart created on demand)
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cart cart;

    // One-to-Many relationship with Order
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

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
     * Get the user's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Check if user has admin role
     */
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /**
     * Add an address to this user
     */
    public void addAddress(Address address) {
        addresses.add(address);
        address.setUser(this);
    }

    /**
     * Remove an address from this user
     */
    public void removeAddress(Address address) {
        addresses.remove(address);
        address.setUser(null);
    }
}
