package com.store.api.payments;

import com.store.api.entities.Order;

import java.util.Optional;

/**
 * PaymentGateway - Interface for payment gateway abstraction.
 *
 * Lesson 86 - Decoupling from Stripe:
 * "We're going to create a new class and move all the Stripe related details
 * inside that class. So that class is going to encapsulate all the Stripe details."
 *
 * Lesson 90 - Refactoring the Webhook Logic:
 * "Our payment gateway should have a capability to take a request and give us
 * a payment result. Note that in this design there is nothing specific to Stripe."
 *
 * This interface defines the contract for payment processing operations.
 * It allows the application to be decoupled from specific payment providers,
 * enabling easy switching between providers (Stripe, PayPal, etc.) or
 * using different providers for different scenarios.
 *
 * Design Pattern: Strategy Pattern
 * - Different implementations can be swapped at runtime
 * - Application code depends on abstraction, not concrete implementations
 * - Easy to add new payment providers without modifying existing code
 *
 * Current Implementation:
 * - StripePaymentGateway: Production payment processing via Stripe
 *
 * Future Implementations (potential):
 * - PayPalPaymentGateway: PayPal integration
 * - MockPaymentGateway: Testing without real transactions
 *
 * Key Operations:
 * 1. createCheckoutSession: Initialize a payment session for an order
 * 2. parseWebhookRequest: Process webhook and extract payment result
 */
public interface PaymentGateway {

    /**
     * Create a checkout session for processing payment.
     *
     * Lesson 84 - Creating a Checkout Session:
     * "To create a checkout session, we use a class called SessionCreateParams.
     * This gives us a builder. We get the builder and set a bunch of properties."
     *
     * This method initiates a payment flow by creating a session with the
     * payment provider. The returned CheckoutSession contains the URL
     * where the customer should be redirected to complete payment.
     *
     * Flow:
     * 1. Create session with order details (items, amounts, currency)
     * 2. Configure success/cancel URLs for redirects
     * 3. Store order ID in metadata for webhook processing
     * 4. Return session with checkout URL
     *
     * @param order The order to process payment for
     * @return CheckoutSession containing the checkout URL
     * @throws PaymentException if session creation fails
     */
    CheckoutSession createCheckoutSession(Order order);

    /**
     * Parse a webhook request and extract payment result.
     *
     * Lesson 90 - Refactoring the Webhook Logic:
     * "What is the purpose of these lines? All these lines for deserializing
     * the event data... is for extracting the order ID from the event."
     *
     * Payment providers send webhook events to notify the application
     * of payment status changes (successful, failed, etc.).
     * This method processes these events and returns a PaymentResult
     * if the event is relevant to our order processing.
     *
     * Events that produce results:
     * - payment_intent.succeeded: Returns PaymentResult with PAID status
     * - payment_intent.payment_failed: Returns PaymentResult with FAILED status
     *
     * Events that are ignored (return empty Optional):
     * - checkout.session.completed (redundant with payment_intent)
     * - charge.succeeded (also redundant)
     * - Other event types not relevant to order status
     *
     * @param request WebhookRequest containing headers and payload
     * @return Optional containing PaymentResult if event is relevant, empty otherwise
     * @throws PaymentException if webhook verification fails or signature is invalid
     */
    Optional<PaymentResult> parseWebhookRequest(WebhookRequest request);

    /**
     * Get the name of this payment gateway.
     *
     * @return Gateway name (e.g., "Stripe", "PayPal")
     */
    String getGatewayName();

    /**
     * Check if the gateway is properly configured and available.
     *
     * Checks that all required configuration (API keys, webhook secrets)
     * is present and the gateway is ready to process payments.
     *
     * @return true if gateway is ready to process payments
     */
    boolean isAvailable();
}
