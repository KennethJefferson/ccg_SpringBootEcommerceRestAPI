package com.store.api.services;

import com.store.api.dtos.JwtResponse;
import com.store.api.dtos.LoginRequest;
import com.store.api.dtos.UserDto;
import com.store.api.entities.User;
import com.store.api.exceptions.UserNotFoundException;
import com.store.api.mappers.UserMapper;
import com.store.api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService - Service for authentication operations.
 *
 * As explained in lesson 49 (Token-Based Authentication):
 * The user sends their username and password to the server.
 * The server validates them and generates a token.
 *
 * Lesson 60 (Accessing the Current User):
 * We call SecurityContextHolder.getContext().getAuthentication().
 * This returns the authentication object. Next we call getPrincipal().
 *
 * Lesson 61 (Enhancing the JWT Payload):
 * After we authenticate the user, we use the user repository to fetch the user object.
 * Then we pass the entire user object to the generateToken method.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public JwtResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String accessToken = jwtService.generateAccessToken(user);

        return new JwtResponse(accessToken);
    }

    @Transactional(readOnly = true)
    public JwtResponse refreshToken(String refreshToken) {
        if (!jwtService.validateToken(refreshToken)) {
            throw new BadCredentialsException("Refresh token expired or invalid");
        }

        Long userId = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        String accessToken = jwtService.generateAccessToken(user);

        return new JwtResponse(accessToken);
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UserNotFoundException("No authenticated user found");
        }

        Object principal = authentication.getPrincipal();

        User user;
        if (principal instanceof Long) {
            Long userId = (Long) principal;
            user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
        } else {
            String email = principal.toString();
            user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
        }

        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public User getCurrentUserEntity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UserNotFoundException("No authenticated user found");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Long) {
            Long userId = (Long) principal;
            return userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
        } else {
            String email = principal.toString();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
        }
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UserNotFoundException("No authenticated user found");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Long) {
            return (Long) principal;
        } else {
            User user = userRepository.findByEmail(principal.toString())
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
            return user.getId();
        }
    }

    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
               authentication.isAuthenticated() &&
               !"anonymousUser".equals(authentication.getPrincipal());
    }

    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role));
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }
}
