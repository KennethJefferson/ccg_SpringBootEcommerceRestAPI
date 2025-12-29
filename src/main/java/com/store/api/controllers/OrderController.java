package com.store.api.controllers;

import com.store.api.dtos.OrderDto;
import com.store.api.entities.OrderStatus;
import com.store.api.services.OrderService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * OrderController - REST controller for order retrieval.
 *
 * Provides endpoints for authenticated users to view their orders:
 * - GET /orders       - Get all orders for the current user
 * - GET /orders/{id}  - Get a specific order by ID
 *
 * All endpoints require authentication (JWT token in Authorization header).
 * Order creation is handled by CheckoutController as part of the payment flow.
 *
 * Key security considerations:
 * - Users can only view their own orders
 * - Admin users can view any order (via AdminController)
 * - Order creation only happens through successful checkout
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management for authenticated users")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    /**
     * Get all orders for the currently authenticated user.
     *
     * Returns orders sorted by creation date (newest first).
     * Each order includes:
     * - Order ID and status
     * - Order items with product details
     * - Total price
     * - Creation timestamp
     *
     * @return List of user's orders
     */
    @GetMapping
    @Operation(summary = "Get my orders",
               description = "Returns all orders for the currently authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = OrderDto.class)))),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<List<OrderDto>> getMyOrders() {
        List<OrderDto> orders = orderService.getMyOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Get a specific order by ID.
     *
     * Only returns the order if it belongs to the currently authenticated user.
     * Returns 404 if the order doesn't exist or belongs to another user.
     *
     * @param orderId The order ID
     * @return The order details
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID",
               description = "Returns a specific order if it belongs to the current user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(schema = @Schema(implementation = OrderDto.class))),
            @ApiResponse(responseCode = "401", description = "Not authenticated"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<OrderDto> getOrderById(
            @Parameter(description = "Order ID") @PathVariable Long orderId) {
        OrderDto order = orderService.getMyOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    /**
     * Get orders filtered by status.
     *
     * Allows users to filter their orders by status:
     * - PENDING - Order placed, awaiting payment
     * - PAID - Payment received, processing
     * - SHIPPED - Order shipped
     * - DELIVERED - Order delivered
     * - CANCELLED - Order cancelled
     *
     * @param status The order status to filter by
     * @return List of orders with the given status
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get orders by status",
               description = "Returns orders filtered by status for the current user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Orders retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = OrderDto.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid status"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<List<OrderDto>> getOrdersByStatus(
            @Parameter(description = "Order status") @PathVariable OrderStatus status) {
        List<OrderDto> orders = orderService.getMyOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }
}
