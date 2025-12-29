package com.store.api.controllers;

import com.store.api.dtos.AddItemToCartRequest;
import com.store.api.dtos.CartDto;
import com.store.api.dtos.CartItemDto;
import com.store.api.dtos.UpdateCartItemRequest;
import com.store.api.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

/**
 * CartController - REST controller for shopping cart operations.
 *
 * As demonstrated in lessons 39-43 (Shopping Cart Capstone Project):
 * This controller implements a fully functional shopping cart API.
 *
 * Endpoints:
 * - POST   /carts              - Create a new cart
 * - GET    /carts/{cartId}     - Get cart with items
 * - POST   /carts/{cartId}/items - Add item to cart
 * - PUT    /carts/{cartId}/items/{productId} - Update item quantity
 * - DELETE /carts/{cartId}/items/{productId} - Remove item from cart
 * - DELETE /carts/{cartId}     - Clear all items from cart
 *
 * Key patterns applied:
 * 1. RESTful URL structure with resource hierarchy (/carts/{id}/items)
 * 2. Proper HTTP methods for CRUD operations
 * 3. Request validation using @Valid annotation
 * 4. Meaningful error messages in responses
 * 5. Service layer for business logic
 */
@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
@Tag(name = "Carts", description = "Shopping cart management APIs")
public class CartController {

    private final CartService cartService;

    /**
     * Create a new shopping cart.
     *
     * As shown in lesson 39 - Creating a Shopping Cart:
     * - Cart gets a UUID identifier for anonymous cart support
     * - Returns 201 Created with Location header
     *
     * @return The created cart
     */
    @PostMapping
    @Operation(summary = "Create a new shopping cart",
               description = "Creates an empty shopping cart with a unique UUID identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cart created successfully",
                    content = @Content(schema = @Schema(implementation = CartDto.class)))
    })
    public ResponseEntity<CartDto> createCart() {
        CartDto cart = cartService.createCart();
        URI location = URI.create("/carts/" + cart.getId());
        return ResponseEntity.created(location).body(cart);
    }

    /**
     * Get a cart by its ID.
     *
     * As shown in lesson 41 - Getting a Cart:
     * - Returns cart with all items and calculated total price
     * - Uses entity graph to fetch items eagerly (single query)
     *
     * @param cartId The cart UUID
     * @return The cart with items
     */
    @GetMapping("/{cartId}")
    @Operation(summary = "Get a shopping cart",
               description = "Retrieves a cart with all its items and calculated totals")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart found",
                    content = @Content(schema = @Schema(implementation = CartDto.class))),
            @ApiResponse(responseCode = "404", description = "Cart not found",
                    content = @Content)
    })
    public ResponseEntity<CartDto> getCart(
            @Parameter(description = "Cart UUID") @PathVariable UUID cartId) {
        CartDto cart = cartService.getCart(cartId);
        return ResponseEntity.ok(cart);
    }

    /**
     * Add an item to the cart.
     *
     * As shown in lesson 40 - Adding a Product to the Cart:
     * - If product already in cart, increment quantity
     * - If not, create new cart item
     * - Returns 201 Created with the cart item
     *
     * Error handling:
     * - 404 if cart not found
     * - 400 if product ID is invalid (bad request, not 404)
     *
     * @param cartId  The cart UUID
     * @param request Request with product ID and quantity
     * @return The added/updated cart item
     */
    @PostMapping("/{cartId}/items")
    @Operation(summary = "Add an item to the cart",
               description = "Adds a product to the cart. If product already exists, increments quantity.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item added to cart",
                    content = @Content(schema = @Schema(implementation = CartItemDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid product ID"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    public ResponseEntity<CartItemDto> addItem(
            @Parameter(description = "Cart UUID") @PathVariable UUID cartId,
            @Valid @RequestBody AddItemToCartRequest request) {

        CartItemDto cartItem = cartService.addItem(cartId, request);

        // Return 201 Created with the cart item
        // As shown in lesson 40: use ResponseEntity.status(HttpStatus.CREATED).body()
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItem);
    }

    /**
     * Update a cart item quantity.
     *
     * As shown in lesson 42 - Updating a Cart Item:
     * - Uses PUT to /carts/{cartId}/items/{productId}
     * - RESTful hierarchy: cart -> items -> specific product
     * - If quantity <= 0, removes the item
     *
     * Error handling:
     * - 404 if cart not found (with message "Cart not found")
     * - 404 if product not in cart (with message "Product was not found in the cart")
     *
     * @param cartId    The cart UUID
     * @param productId The product ID to update
     * @param request   Request with new quantity
     * @return The updated cart item
     */
    @PutMapping("/{cartId}/items/{productId}")
    @Operation(summary = "Update cart item quantity",
               description = "Updates the quantity of a product in the cart. Set to 0 to remove.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item updated",
                    content = @Content(schema = @Schema(implementation = CartItemDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid quantity"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found")
    })
    public ResponseEntity<CartItemDto> updateItem(
            @Parameter(description = "Cart UUID") @PathVariable UUID cartId,
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        CartItemDto cartItem = cartService.updateItem(cartId, productId, request);
        return ResponseEntity.ok(cartItem);
    }

    /**
     * Remove an item from the cart.
     *
     * @param cartId    The cart UUID
     * @param productId The product ID to remove
     * @return 204 No Content on success
     */
    @DeleteMapping("/{cartId}/items/{productId}")
    @Operation(summary = "Remove an item from the cart",
               description = "Removes a product from the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item removed"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found")
    })
    public ResponseEntity<Void> removeItem(
            @Parameter(description = "Cart UUID") @PathVariable UUID cartId,
            @Parameter(description = "Product ID") @PathVariable Long productId) {

        cartService.removeItem(cartId, productId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Clear all items from the cart.
     *
     * @param cartId The cart UUID
     * @return 204 No Content on success
     */
    @DeleteMapping("/{cartId}")
    @Operation(summary = "Clear the cart",
               description = "Removes all items from the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cart cleared"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "Cart UUID") @PathVariable UUID cartId) {

        cartService.clearCart(cartId);
        return ResponseEntity.noContent().build();
    }
}
