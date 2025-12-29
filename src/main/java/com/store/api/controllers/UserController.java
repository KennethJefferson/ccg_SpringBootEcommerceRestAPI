package com.store.api.controllers;

import com.store.api.dtos.ChangePasswordRequest;
import com.store.api.dtos.RegisterUserRequest;
import com.store.api.dtos.UpdateUserRequest;
import com.store.api.dtos.UserDto;
import com.store.api.entities.User;
import com.store.api.mappers.UserMapper;
import com.store.api.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * REST Controller for User operations.
 *
 * Following patterns from lessons 17-28:
 * - Lesson 17: Using ResponseEntity for customizing HTTP status codes
 * - Lesson 18: Using DTOs to avoid exposing sensitive data like passwords
 * - Lesson 19: Using MapStruct for object mapping
 * - Lesson 21: Extracting query parameters for sorting
 * - Lesson 24: Extracting request body for creating/updating resources
 * - Lesson 25: Creating resources with POST and returning 201 status
 * - Lesson 26: Updating resources with PUT
 * - Lesson 27: Deleting resources with DELETE
 * - Lesson 28: Action-based updates with POST (change password)
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Valid fields for sorting users.
     * As shown in lesson 21 - we validate sort parameters to prevent errors.
     */
    private static final Set<String> VALID_SORT_FIELDS = Set.of("email", "firstName", "lastName", "createdAt");

    /**
     * Get all users with optional sorting.
     *
     * As shown in lesson 21 - we use @RequestParam to extract query parameters.
     * The sort parameter is optional - if not provided or invalid, defaults to "createdAt".
     *
     * @param sortBy Optional sort field (email, firstName, lastName, createdAt)
     * @return List of user DTOs
     */
    @GetMapping
    public List<UserDto> getAllUsers(
            @RequestParam(name = "sort", required = false, defaultValue = "") String sortBy) {

        // Validate sort parameter - if invalid, default to createdAt
        if (!VALID_SORT_FIELDS.contains(sortBy)) {
            sortBy = "createdAt";
        }

        List<User> users = userRepository.findAll(Sort.by(sortBy));
        return users.stream()
                .map(userMapper::toDto)
                .toList();
    }

    /**
     * Get a single user by ID.
     *
     * As shown in lesson 17 - we use ResponseEntity to return 404 if not found.
     *
     * @param id User ID from path variable
     * @return User DTO or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable("id") Long id) {
        return userRepository.findById(id)
                .map(user -> ResponseEntity.ok(userMapper.toDto(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new user (registration endpoint).
     *
     * As shown in lessons 24-25:
     * - Use @RequestBody to receive JSON data
     * - Use separate DTO (RegisterUserRequest) that includes password but not id
     * - Return 201 Created status with location header
     *
     * @param request Registration data (name, email, password)
     * @param uriBuilder For building the location URI
     * @return Created user DTO with 201 status
     */
    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @Valid @RequestBody RegisterUserRequest request,
            UriComponentsBuilder uriBuilder) {

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        // Map request to entity
        User user = userMapper.toEntity(request);

        // TODO: In a real application, hash the password before saving
        // user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Save to database - ID will be generated
        user = userRepository.save(user);

        // Map back to DTO
        UserDto userDto = userMapper.toDto(user);

        // Build location URI for the created resource
        URI location = uriBuilder
                .path("/users/{id}")
                .buildAndExpand(user.getId())
                .toUri();

        // Return 201 Created with location header and body
        return ResponseEntity.created(location).body(userDto);
    }

    /**
     * Update an existing user.
     *
     * As shown in lesson 26:
     * - Use PUT method for updating resources
     * - Validate that the resource exists first
     * - Use separate DTO (UpdateUserRequest) for update data
     * - Use @MappingTarget in mapper to update existing entity
     *
     * @param id User ID from path variable
     * @param request Update data (firstName, lastName, email)
     * @return Updated user DTO or 404 if not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        // First check if user exists - return 404 if not
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // Check if email is being changed to one that already exists
        if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        // Update entity with request data using mapper
        userMapper.update(request, user);

        // Save updated entity
        user = userRepository.save(user);

        // Map to DTO and return
        UserDto userDto = userMapper.toDto(user);
        return ResponseEntity.ok(userDto);
    }

    /**
     * Delete a user.
     *
     * As shown in lesson 27:
     * - Use DELETE method
     * - Check if resource exists (return 404 if not)
     * - Return 204 No Content on success
     *
     * @param id User ID from path variable
     * @return 204 No Content if successful, 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Change a user's password.
     *
     * As shown in lesson 28 - Handling Action-Based Updates:
     * Some updates represent an ACTION rather than just modifying a field.
     * Changing password is such an action because:
     * - It requires old password verification for security
     * - We are "creating a request to perform an action" - hence POST
     * - It has different validation rules than basic account updates
     *
     * Uses POST instead of PUT/PATCH because we are creating a
     * "change password request" action, not just updating a field.
     *
     * Returns:
     * - 404 if user not found
     * - 401 Unauthorized if old password is incorrect
     * - 204 No Content on success
     *
     * @param id User ID from path variable
     * @param request Change password data (oldPassword, newPassword)
     * @return 204 No Content on success, or appropriate error
     */
    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(
            @PathVariable("id") Long id,
            @Valid @RequestBody ChangePasswordRequest request) {

        // First check if user exists - return 404 if not
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // Validate old password - return 401 Unauthorized if incorrect
        // Note: In production, this would compare hashed passwords
        if (!user.getPassword().equals(request.getOldPassword())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        // Update password
        // TODO: In production, hash the new password before saving
        // user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPassword(request.getNewPassword());

        // Save updated user
        userRepository.save(user);

        // Return 204 No Content
        return ResponseEntity.noContent().build();
    }
}
