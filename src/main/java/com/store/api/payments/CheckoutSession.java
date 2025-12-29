package com.store.api.payments;

/**
 * CheckoutSession - Domain object for checkout session.
 *
 * Represents a payment checkout session created by the payment gateway.
 * This is a gateway-agnostic representation that encapsulates the
 * information needed for the client to complete payment.
 *
 * Usage Flow:
 * 1. Client requests checkout for their cart
 * 2. Server creates order and checkout session via payment gateway
 * 3. Server returns CheckoutSession with URL
 * 4. Client redirects to checkout URL to complete payment
 * 5. Payment gateway redirects back to success/cancel URL
 * 6. Webhook notifies server of payment result
 *
 * Design:
 * - Immutable record for thread safety
 * - Contains only data needed for checkout flow
 * - Gateway-agnostic (works with any payment provider)
 */
public record CheckoutSession(
        /**
         * The unique session ID from the payment gateway.
         * Used to track and verify the payment session.
         */
        String sessionId,

        /**
         * The URL where the customer should be redirected to complete payment.
         * This is typically a hosted payment page from the gateway (e.g., Stripe Checkout).
         */
        String checkoutUrl,

        /**
         * Optional payment intent ID (for gateways that use this concept).
         * Stripe uses payment intents to track the lifecycle of a payment.
         */
        String paymentIntentId,

        /**
         * The order ID associated with this checkout session.
         * Used to update the order when payment completes.
         */
        Long orderId,

        /**
         * Session expiration time in seconds from creation.
         * Sessions typically expire after 24 hours if not completed.
         */
        Long expiresAt
) {
    /**
     * Create a simple CheckoutSession with just URL and session ID.
     *
     * @param sessionId   The session ID from payment gateway
     * @param checkoutUrl The URL to redirect customer to
     * @param orderId     The associated order ID
     * @return CheckoutSession instance
     */
    public static CheckoutSession of(String sessionId, String checkoutUrl, Long orderId) {
        return new CheckoutSession(sessionId, checkoutUrl, null, orderId, null);
    }

    /**
     * Create a CheckoutSession with all details.
     *
     * @param sessionId       The session ID from payment gateway
     * @param checkoutUrl     The URL to redirect customer to
     * @param paymentIntentId The payment intent ID
     * @param orderId         The associated order ID
     * @param expiresAt       Expiration timestamp
     * @return CheckoutSession instance
     */
    public static CheckoutSession withPaymentIntent(
            String sessionId,
            String checkoutUrl,
            String paymentIntentId,
            Long orderId,
            Long expiresAt
    ) {
        return new CheckoutSession(sessionId, checkoutUrl, paymentIntentId, orderId, expiresAt);
    }

    /**
     * Check if this session has expired.
     *
     * @return true if the session has expired
     */
    public boolean isExpired() {
        if (expiresAt == null) {
            return false;
        }
        return System.currentTimeMillis() / 1000 > expiresAt;
    }

    /**
     * Check if the session has a valid checkout URL.
     *
     * @return true if checkout URL is present and not empty
     */
    public boolean hasValidCheckoutUrl() {
        return checkoutUrl != null && !checkoutUrl.isBlank();
    }
}
