package com.store.api.controllers;

import com.store.api.dtos.CheckoutRequest;
import com.store.api.dtos.CheckoutResponse;
import com.store.api.entities.*;
import com.store.api.repositories.CartRepository;
import com.store.api.repositories.OrderRepository;
import com.store.api.services.AuthService;
import com.store.api.services.CartService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * CheckoutController - REST controller for checkout operations.
 *
 * As explained in lesson 74 (Checking Out):
 * "We're ready to implement the checkout endpoint."
 *
 * Endpoint: POST /checkout
 *
 * Flow:
 * 1. Validate cart exists
 * 2. Validate cart is not empty
 * 3. Create order from cart items
 * 4. Save order
 * 5. Clear the cart
 * 6. Return order ID
 *
 * Error handling (lesson 74):
 * "If cart doesn't exist, we should return a 400 error.
 * You might be wondering why we are not returning a 404 or not found error.
 * Here's the reason. This request is for initiating an action. We're initiating
 * the checkout action. This is like calling a function and cart id is an argument
 * to that function. Whenever we call a function and provide bad arguments,
 * the server should return a 400 error."
 */
@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
@Tag(name = "Checkout", description = "Checkout and order creation endpoints")
@SecurityRequirement(name = "bearerAuth")
public class CheckoutController {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final AuthService authService;
    private final CartService cartService;

    /**
     * Process checkout for a cart.
     *
     * As explained in lesson 74:
     * "Now, here we have a few scenarios we have to implement.
     * If cart doesn't exist, we should return a 400 error.
     * If the cart is empty, again, we should return a 400 error.
     * We want to create an order, save it, and clear the cart."
     *
     * Request body:
     * {
     *   "cartId": "550e8400-e29b-41d4-a716-446655440000"
     * }
     *
     * Response (success):
     * {
     *   "orderId": 123
     * }
     *
     * Response (error - cart not found):
     * {
     *   "error": "Cart not found"
     * }
     *
     * Response (error - cart empty):
     * {
     *   "error": "Cart is empty"
     * }
     *
     * @param request The checkout request containing the cart ID
     * @return Response with order ID or error
     */
    @PostMapping
    @Operation(summary = "Checkout cart",
               description = "Creates an order from the cart and clears the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Order created successfully",
                    content = @Content(schema = @Schema(implementation = CheckoutResponse.class))),
            @ApiResponse(responseCode = "400", description = "Cart not found or empty"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
    })
    public ResponseEntity<?> checkout(@Valid @RequestBody CheckoutRequest request) {

        // Step 1: Validate cart exists
        // As explained in lesson 74:
        // "Use cart repository to find a cart by id or we can use the method that we
        // implemented earlier in the course. That is getCartWithItems. Because whenever
        // we want to get a cart, we also need the items."
        Cart cart = cartRepository.findByIdWithItems(request.getCartId())
                .orElse(null);

        if (cart == null) {
            // Return 400 error for invalid cart ID (not 404)
            // As explained in lesson 74:
            // "This request is for initiating an action. We're initiating the checkout action.
            // This is like calling a function and cart id is an argument to that function.
            // Whenever we call a function and provide bad arguments, the server should return a 400 error."
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cart not found"));
        }

        // Step 2: Validate cart is not empty
        // As explained in lesson 74:
        // "If the cart is empty, again, we should return a 400 error."
        if (cart.getItems().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cart is empty"));
        }

        // Step 3: Create order from cart
        // As explained in lesson 74:
        // "We have to convert this cart object to an order object."
        Order order = new Order();
        order.setTotalAmount(cart.getTotalPrice());
        order.setStatus(OrderStatus.PENDING);

        // Get current authenticated user
        // As explained in lesson 74:
        // "Next we set the customer. Now here we need the current user.
        // We call auth service then we call get current user."
        User currentUser = authService.getCurrentUserEntity();
        order.setUser(currentUser);

        // Step 4: Convert cart items to order items
        // As explained in lesson 74:
        // "Next we go to our cart items and iterate over them.
        // In each iteration we create an order item."
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setProductName(cartItem.getProduct().getName());
            orderItem.setQuantity(cartItem.getQuantity());

            // Set unit price from product
            // As explained in lesson 74:
            // "We forgot to set unit price of each order item.
            // We should also set the unit price which we can get from the product."
            orderItem.setProductPrice(cartItem.getProduct().getPrice());

            // Total price is calculated automatically by OrderItem.calculateSubtotal()
            // which is called in the setter

            order.getItems().add(orderItem);
        }

        // Step 5: Save order (cascade saves order items)
        // As explained in lesson 74:
        // "By default when we save a parent, the children are not saved.
        // To save them, we should set cascade to cascade type persist."
        orderRepository.save(order);

        // Step 6: Clear the cart
        // As explained in lesson 74:
        // "And then clear the cart. We implemented this earlier in the course
        // so here we simply use cart service and clear the cart with the given ID."
        cartService.clearCart(request.getCartId());

        // Step 7: Return the order ID
        // As explained in lesson 74:
        // "Finally we should return the response. So here we return a response entity
        // with a status of okay and pass a new checkout response."
        return ResponseEntity.ok(new CheckoutResponse(order.getId()));
    }
}
