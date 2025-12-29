package com.store.api.controllers;

import com.store.api.dtos.OrderDto;
import com.store.api.dtos.UserDto;
import com.store.api.entities.OrderStatus;
import com.store.api.services.OrderService;
import com.store.api.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AdminController - REST controller for admin-only endpoints.
 *
 * All endpoints in this controller require ADMIN role.
 * Uses @PreAuthorize("hasRole('ADMIN')") for role-based authorization.
 *
 * Provides admin capabilities:
 * - GET  /admin/users           - List all users
 * - GET  /admin/users/{id}      - Get a specific user
 * - DELETE /admin/users/{id}    - Delete a user
 * - GET  /admin/orders          - List all orders
 * - GET  /admin/orders/{id}     - Get a specific order
 * - PUT  /admin/orders/{id}/status - Update order status
 *
 * Security:
 * - Requires authentication (JWT token)
 * - Requires ADMIN role (checked via @PreAuthorize)
 * - Returns 403 Forbidden if user doesn't have admin role
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserService userService;
    private final OrderService orderService;

    // ==================== User Management ====================

    /**
     * Get all users.
     *
     * @return List of all users
     */
    @GetMapping("/users")
    @Operation(summary = "List all users",
               description = "Returns a list of all registered users (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = UserDto.class)))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)")
    })
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Get a user by ID.
     *
     * @param userId The user ID
     * @return The user details
     */
    @GetMapping("/users/{userId}")
    @Operation(summary = "Get user by ID",
               description = "Returns a specific user's details (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserDto> getUserById(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        UserDto user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    /**
     * Delete a user.
     *
     * @param userId The user ID
     * @return 204 No Content on success
     */
    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Delete user",
               description = "Deletes a user account (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Order Management ====================

    /**
     * Get all orders.
     *
     * @return List of all orders
     */
    @GetMapping("/orders")
    @Operation(summary = "List all orders",
               description = "Returns all orders in the system (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = OrderDto.class)))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)")
    })
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        List<OrderDto> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders filtered by status.
     *
     * @param status The order status to filter by
     * @return List of orders with the given status
     */
    @GetMapping("/orders/status/{status}")
    @Operation(summary = "List orders by status",
               description = "Returns orders filtered by status (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = OrderDto.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid status"),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)")
    })
    public ResponseEntity<List<OrderDto>> getOrdersByStatus(
            @Parameter(description = "Order status") @PathVariable OrderStatus status) {
        List<OrderDto> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get a specific order by ID.
     *
     * @param orderId The order ID
     * @return The order details
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get order by ID",
               description = "Returns a specific order's details (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderDto> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long orderId) {
        OrderDto order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    /**
     * Get orders for a specific user.
     *
     * @param userId The user ID
     * @return List of the user's orders
     */
    @GetMapping("/users/{userId}/orders")
    @Operation(summary = "Get user's orders",
               description = "Returns all orders for a specific user (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = OrderDto.class)))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<OrderDto>> getUserOrders(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        List<OrderDto> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Update an order's status.
     *
     * Valid status transitions:
     * - PENDING -> PAID, CANCELLED
     * - PAID -> SHIPPED, CANCELLED
     * - SHIPPED -> DELIVERED
     * - DELIVERED -> (no further transitions)
     * - CANCELLED -> (no further transitions)
     *
     * @param orderId The order ID
     * @param request Request body with new status
     * @return The updated order
     */
    @PutMapping("/orders/{orderId}/status")
    @Operation(summary = "Update order status",
               description = "Changes the status of an order (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated",
                    content = @Content(schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid status transition"),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderDto> updateOrderStatus(
            @Parameter(description = "Order ID") @PathVariable Long orderId,
            @RequestBody Map<String, String> request) {

        String statusStr = request.get("status");
        if (statusStr == null || statusStr.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + statusStr);
        }

        OrderDto order = orderService.updateOrderStatus(orderId, newStatus);
        return ResponseEntity.ok(order);
    }

    // ==================== Dashboard Stats ====================

    /**
     * Get admin dashboard statistics.
     *
     * Returns summary counts:
     * - Total users
     * - Total orders
     * - Orders by status
     *
     * @return Map of statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get dashboard stats",
               description = "Returns summary statistics for the admin dashboard")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "403", description = "Not authorized (requires ADMIN role)")
    })
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        List<UserDto> users = userService.getAllUsers();
        List<OrderDto> orders = orderService.getAllOrders();

        long pendingOrders = orders.stream()
                .filter(o -> OrderStatus.PENDING.name().equals(o.getStatus()))
                .count();
        long paidOrders = orders.stream()
                .filter(o -> OrderStatus.PAID.name().equals(o.getStatus()))
                .count();
        long shippedOrders = orders.stream()
                .filter(o -> OrderStatus.SHIPPED.name().equals(o.getStatus()))
                .count();
        long deliveredOrders = orders.stream()
                .filter(o -> OrderStatus.DELIVERED.name().equals(o.getStatus()))
                .count();

        Map<String, Object> stats = Map.of(
                "totalUsers", users.size(),
                "totalOrders", orders.size(),
                "ordersByStatus", Map.of(
                        "pending", pendingOrders,
                        "paid", paidOrders,
                        "shipped", shippedOrders,
                        "delivered", deliveredOrders
                )
        );

        return ResponseEntity.ok(stats);
    }
}
