package com.store.api.payments;

import com.store.api.entities.Cart;
import com.store.api.entities.CartItem;
import com.store.api.entities.Order;
import com.store.api.entities.User;
import com.store.api.exceptions.CartEmptyException;
import com.store.api.exceptions.CartNotFoundException;
import com.store.api.repositories.CartRepository;
import com.store.api.repositories.OrderRepository;
import com.store.api.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CheckoutService - Service for checkout and payment business logic.
 *
 * Lesson 85 - Handling Stripe Errors:
 * "We have multiple operations that should be either completed together or
 * none of them should be completed... This is what we call an atomic operation.
 * This is why we have to make this method transactional."
 *
 * Lesson 90 - Refactoring the Webhook Logic:
 * "In this method, we have two types of logic. Some logic is specific to Stripe...
 * But the other logic is about updating the order status. And this is not tied
 * to a particular payment gateway."
 *
 * Handles the complete checkout flow:
 * 1. Validate cart (exists, has items, belongs to user)
 * 2. Create order from cart items
 * 3. Create payment session via PaymentGateway (decoupled from Stripe)
 * 4. Return checkout session details
 * 5. Handle payment completion via webhooks
 *
 * Design Decisions:
 * - Order is created BEFORE payment to track pending orders
 * - Cart is cleared only AFTER successful payment (via webhook)
 * - Uses PaymentGateway abstraction for provider flexibility
 * - Transactional boundaries ensure data consistency
 *
 * Order Status Flow:
 * PENDING -> PAID -> PROCESSING -> SHIPPED -> DELIVERED
 *     |               |
 *     +-> CANCELLED <-+
 *     +-> FAILED
 */
@Service
@RequiredArgsConstructor
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;
    private final AuthService authService;

    /**
     * Process checkout for a cart.
     *
     * Lesson 84-86 - Creating Checkout Session:
     * This is the main entry point for the checkout flow.
     * Creates an order from the cart and initiates payment.
     *
     * Lesson 85 - Transactional:
     * "This makes perfect sense because here we have multiple operations that
     * should be either completed together or none of them should be completed."
     *
     * @param request The checkout request containing cart ID
     * @return CheckoutResponse with order ID and payment URL
     * @throws CartNotFoundException if cart doesn't exist
     * @throws CartEmptyException    if cart has no items
     * @throws PaymentException      if payment session creation fails
     */
    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        UUID cartId = request.cartId();
        log.info("Processing checkout for cart: {}", cartId);

        // 1. Find and validate cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException(cartId));

        // 2. Validate cart has items
        if (cart.isEmpty()) {
            throw new CartEmptyException(cartId);
        }

        // 3. Get or validate user
        User user = getOrValidateUser(cart);

        // 4. Create order from cart with PENDING status
        Order order = createOrderFromCart(cart, user);
        order = orderRepository.save(order);
        log.info("Created order {} from cart {}", order.getId(), cartId);

        // 5. Create checkout session via payment gateway
        // Lesson 86: "We are not working with a particular implementation like Stripe.
        // We are working with an abstraction."
        try {
            CheckoutSession session = paymentGateway.createCheckoutSession(order);

            // 6. Clear the cart after successful session creation
            cart.clear();
            cartRepository.save(cart);

            log.info("Checkout session created for order {}: {}", order.getId(), session.sessionId());

            return CheckoutResponse.fromSession(session);

        } catch (PaymentException e) {
            // Lesson 85: "In the catch clause, we delete the order and re-throw
            // the exception... Because otherwise, the client might attempt multiple
            // times, and we end up creating an order that has no meaning."
            log.error("Failed to create checkout session for order {}: {}",
                    order.getId(), e.getMessage());
            orderRepository.delete(order);
            throw e;
        }
    }

    /**
     * Handle webhook event from payment gateway.
     *
     * Lesson 90 - Refactoring the Webhook Logic:
     * "Look at this code. It's only a few lines of code. It's self explanatory.
     * You can read it like a story. So, we're asking our payment gateway,
     * whatever it is, it could be Stripe or PayPal or whatever, we ask it to
     * parse this webhook request. If we get a payment result, then we update
     * the status of our order."
     *
     * @param request WebhookRequest containing headers and payload
     */
    @Transactional
    public void handleWebhookEvent(WebhookRequest request) {
        // Ask payment gateway to parse the webhook request
        // If we get a payment result, update the order status
        paymentGateway.parseWebhookRequest(request)
                .ifPresent(paymentResult -> {
                    // Lesson 89: "We get the order ID from payment result"
                    var order = orderRepository.findById(paymentResult.getOrderId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Order not found: " + paymentResult.getOrderId()));

                    // Lesson 89: "Instead of hard coding the status of paid,
                    // we pass payment result.get payment status"
                    order.setStatus(paymentResult.getPaymentStatus());
                    orderRepository.save(order);

                    log.info("Order {} status updated to {}",
                            order.getId(), paymentResult.getPaymentStatus());
                });
    }

    /**
     * Get the user for checkout.
     *
     * For authenticated users: returns the current user and validates cart ownership.
     * For anonymous carts: uses the cart's user if present.
     *
     * @param cart The cart being checked out
     * @return The user
     * @throws IllegalStateException if user cannot be determined
     */
    private User getOrValidateUser(Cart cart) {
        // Check if user is authenticated
        if (authService.isAuthenticated()) {
            User currentUser = authService.getCurrentUserEntity();

            // If cart has a user, verify it matches
            if (cart.getUser() != null && !cart.getUser().getId().equals(currentUser.getId())) {
                throw new IllegalStateException("Cart does not belong to current user");
            }

            return currentUser;
        }

        // Anonymous checkout - cart must have a user associated
        if (cart.getUser() != null) {
            return cart.getUser();
        }

        // Anonymous cart without user - not supported
        throw new IllegalStateException("Authentication required for checkout");
    }

    /**
     * Create an order from cart contents.
     *
     * Uses the Aggregate Root pattern:
     * - Order is created with user reference
     * - OrderItems are added through Order.addItemFromCartItem()
     * - Total is calculated automatically
     *
     * @param cart The cart to convert
     * @param user The user placing the order
     * @return The created order (not yet persisted)
     */
    private Order createOrderFromCart(Cart cart, User user) {
        Order order = Order.createForUser(user);

        // Copy cart items to order items
        // Each OrderItem snapshots product info at time of purchase
        for (CartItem cartItem : cart.getItems()) {
            order.addItemFromCartItem(cartItem);
        }

        // Order total is calculated automatically by addItem()
        log.debug("Created order with {} items, total: {}",
                order.getTotalItems(), order.getTotalAmount());

        return order;
    }

    /**
     * Check if payment gateway is available.
     *
     * @return true if payments can be processed
     */
    public boolean isPaymentAvailable() {
        return paymentGateway.isAvailable();
    }
}
