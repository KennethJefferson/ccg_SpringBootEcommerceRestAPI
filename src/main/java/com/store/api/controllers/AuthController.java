package com.store.api.controllers;

import com.store.api.dtos.JwtResponse;
import com.store.api.dtos.LoginRequest;
import com.store.api.dtos.UserDto;
import com.store.api.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AuthController - REST controller for authentication endpoints.
 *
 * Provides endpoints for:
 * - POST /auth/login    - Authenticate user and get JWT token
 * - POST /auth/refresh  - Refresh an expired access token
 * - GET  /auth/me       - Get the currently authenticated user
 * - POST /auth/logout   - Logout (client-side token removal)
 *
 * As explained in lesson 49 (Token-Based Authentication):
 * "The user sends their username and password to the server.
 * The server validates them and generates a token."
 *
 * Authentication flow:
 * 1. Client sends POST /auth/login with email and password
 * 2. Server validates credentials and returns JWT token
 * 3. Client stores token and includes it in Authorization header
 * 4. Format: "Authorization: Bearer <token>"
 *
 * Note: Logout is handled client-side by discarding the token.
 * In stateless JWT authentication, the server doesn't track sessions,
 * so there's nothing to invalidate on the server side.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and token management")
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticate a user and return a JWT token.
     *
     * As explained in lesson 49:
     * "The user sends their username and password to the server.
     * The server checks if credentials are valid. If they are, it generates a token."
     *
     * Request body:
     * {
     *   "email": "user@example.com",
     *   "password": "password123"
     * }
     *
     * Response:
     * {
     *   "accessToken": "eyJhbGciOiJIUzI1NiIs...",
     *   "tokenType": "Bearer"
     * }
     *
     * @param request Login request with email and password
     * @return JWT response with access token
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user",
               description = "Validates credentials and returns a JWT access token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful",
                    content = @Content(schema = @Schema(implementation = JwtResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request format"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh an access token.
     *
     * When the access token expires, the client can use the refresh token
     * to obtain a new access token without requiring the user to log in again.
     *
     * Request body:
     * {
     *   "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
     * }
     *
     * Response:
     * {
     *   "accessToken": "eyJhbGciOiJIUzI1NiIs...",
     *   "tokenType": "Bearer"
     * }
     *
     * @param request Map containing the refresh token
     * @return New JWT response with fresh access token
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token",
               description = "Use a refresh token to obtain a new access token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully",
                    content = @Content(schema = @Schema(implementation = JwtResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    public ResponseEntity<JwtResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        JwtResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    /**
     * Get the currently authenticated user.
     *
     * Requires a valid JWT token in the Authorization header.
     * The token is validated by JwtAuthenticationFilter before this method is called.
     *
     * Authorization: Bearer <token>
     *
     * @return The authenticated user's details
     */
    @GetMapping("/me")
    @Operation(summary = "Get current user",
               description = "Returns the profile of the currently authenticated user",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User details returned",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<UserDto> getCurrentUser() {
        UserDto user = authService.getCurrentUser();
        return ResponseEntity.ok(user);
    }

    /**
     * Logout the current user.
     *
     * In stateless JWT authentication, logout is handled client-side by
     * discarding the token. The server doesn't track sessions, so there's
     * nothing to invalidate on the server side.
     *
     * This endpoint is provided for API completeness and can be used to:
     * - Log the logout event
     * - Add the token to a blacklist (if implemented)
     * - Clear any server-side cache associated with the user
     *
     * Note: True token invalidation would require either:
     * - A token blacklist (adds server-side state)
     * - Short-lived tokens with refresh tokens
     *
     * @return Success message
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout user",
               description = "Logout the current user (client should discard token)",
               security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<Map<String, String>> logout() {
        // In stateless JWT auth, server-side logout is minimal
        // The client is responsible for discarding the token

        // Optional: Log the logout event, add token to blacklist, etc.
        // For now, we just return a success message

        return ResponseEntity.ok(Map.of(
                "message", "Logged out successfully",
                "note", "Please discard your access token"
        ));
    }
}
