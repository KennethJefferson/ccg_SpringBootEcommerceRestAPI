package com.store.api.services;

import com.store.api.dtos.ChangePasswordRequest;
import com.store.api.dtos.RegisterUserRequest;
import com.store.api.dtos.UpdateUserRequest;
import com.store.api.dtos.UserDto;
import com.store.api.entities.Role;
import com.store.api.entities.User;
import com.store.api.exceptions.UserNotFoundException;
import com.store.api.mappers.UserMapper;
import com.store.api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * UserService - Service for user operations.
 *
 * Implements UserDetailsService for Spring Security integration.
 * This is the bridge between our User entity and Spring Security's UserDetails.
 *
 * As demonstrated in the security lessons:
 * - loadUserByUsername() is called by Spring Security during authentication
 * - We load the user from our database and convert to UserDetails
 * - Authorities are derived from the user's role
 *
 * Key responsibilities:
 * 1. User registration with password encoding
 * 2. User retrieval for authentication (UserDetailsService)
 * 3. User profile management (update, password change)
 * 4. Admin user management
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Load user by username for Spring Security authentication.
     *
     * This method is called by Spring Security during the authentication process.
     * We use email as the username since that's our login credential.
     *
     * As explained in lesson 49:
     * "The server checks if credentials are valid. If they are,
     * it generates a token containing everything needed to identify the user."
     *
     * @param email The user's email (used as username)
     * @return UserDetails object for Spring Security
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email));

        // Convert our User entity to Spring Security's UserDetails
        // Authority is derived from the user's role (e.g., "ROLE_USER", "ROLE_ADMIN")
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    /**
     * Register a new user.
     *
     * Registration flow:
     * 1. Check if email is already taken
     * 2. Encode the password using BCrypt
     * 3. Create user with default USER role
     * 4. Save and return user DTO
     *
     * @param request Registration request with name, email, password
     * @return The created user as DTO (without password)
     * @throws IllegalArgumentException if email already exists
     */
    @Transactional
    public UserDto registerUser(RegisterUserRequest request) {
        // Check if email is already taken
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        // Create new user
        User user = new User();

        // Parse name into first and last name
        String[] nameParts = request.getName().trim().split("\\s+", 2);
        user.setFirstName(nameParts[0]);
        user.setLastName(nameParts.length > 1 ? nameParts[1] : "");

        user.setEmail(request.getEmail().toLowerCase());

        // Encode password using BCrypt
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Set default role
        user.setRole(Role.USER);

        // Save user
        user = userRepository.save(user);

        return userMapper.toDto(user);
    }

    /**
     * Get a user by ID.
     *
     * @param id The user ID
     * @return The user as DTO
     * @throws UserNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return userMapper.toDto(user);
    }

    /**
     * Get a user by email.
     *
     * @param email The user's email
     * @return The user as DTO
     * @throws UserNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return userMapper.toDto(user);
    }

    /**
     * Get the User entity by email (for internal use).
     *
     * @param email The user's email
     * @return The user entity
     * @throws UserNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public User getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
    }

    /**
     * Get all users.
     *
     * @return List of all users as DTOs
     */
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    /**
     * Update a user's profile.
     *
     * @param id The user ID
     * @param request Update request with new data
     * @return The updated user as DTO
     * @throws UserNotFoundException if user not found
     */
    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Update fields if provided
        if (request.getName() != null) {
            String[] nameParts = request.getName().trim().split("\\s+", 2);
            user.setFirstName(nameParts[0]);
            user.setLastName(nameParts.length > 1 ? nameParts[1] : "");
        }

        if (request.getEmail() != null) {
            // Check if new email is already taken by another user
            if (!user.getEmail().equalsIgnoreCase(request.getEmail()) &&
                    userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email already in use: " + request.getEmail());
            }
            user.setEmail(request.getEmail().toLowerCase());
        }

        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    /**
     * Change a user's password.
     *
     * @param id The user ID
     * @param request Change password request with old and new password
     * @throws UserNotFoundException if user not found
     * @throws IllegalArgumentException if old password is incorrect
     */
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Encode and set new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * Delete a user.
     *
     * @param id The user ID
     * @throws UserNotFoundException if user not found
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Check if a user with the given email exists.
     *
     * @param email The email to check
     * @return true if user exists
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
