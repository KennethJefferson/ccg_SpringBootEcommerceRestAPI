package com.store.api.payments;

/**
 * CheckoutResponse - DTO for checkout response.
 *
 * Returned to the client after successfully initiating a checkout.
 * Contains all the information the client needs to redirect the
 * user to complete their payment.
 *
 * Response Flow:
 * 1. Server processes CheckoutRequest
 * 2. Server creates order and payment session
 * 3. Server returns this response
 * 4. Client redirects user to checkoutUrl
 * 5. User completes payment on hosted payment page
 * 6. Payment gateway redirects to success/cancel URL
 *
 * Client Usage:
 * ```javascript
 * fetch('/checkout', {
 *     method: 'POST',
 *     body: JSON.stringify({ cartId: 'uuid-here' })
 * })
 * .then(res => res.json())
 * .then(data => {
 *     // Redirect to Stripe Checkout
 *     window.location.href = data.checkoutUrl;
 * });
 * ```
 */
public record CheckoutResponse(
        /**
         * The ID of the created order.
         * Can be used to query order status after payment completes.
         */
        Long orderId,

        /**
         * The URL where the customer should be redirected to complete payment.
         * This is typically a Stripe Checkout page or similar hosted payment form.
         */
        String checkoutUrl,

        /**
         * The checkout session ID from the payment gateway.
         * Useful for debugging and tracking purposes.
         */
        String sessionId,

        /**
         * Message providing additional context.
         * Typically "Checkout session created successfully" on success.
         */
        String message
) {
    /**
     * Create a successful CheckoutResponse.
     *
     * @param orderId     The created order ID
     * @param checkoutUrl The payment URL
     * @param sessionId   The session ID from payment gateway
     * @return CheckoutResponse instance
     */
    public static CheckoutResponse success(Long orderId, String checkoutUrl, String sessionId) {
        return new CheckoutResponse(
                orderId,
                checkoutUrl,
                sessionId,
                "Checkout session created successfully"
        );
    }

    /**
     * Create a CheckoutResponse from a CheckoutSession.
     *
     * @param session The CheckoutSession from payment gateway
     * @return CheckoutResponse instance
     */
    public static CheckoutResponse fromSession(CheckoutSession session) {
        return new CheckoutResponse(
                session.orderId(),
                session.checkoutUrl(),
                session.sessionId(),
                "Checkout session created successfully"
        );
    }

    /**
     * Create an error response (for cases where checkout fails but doesn't throw).
     *
     * @param message Error message
     * @return CheckoutResponse with null values and error message
     */
    public static CheckoutResponse error(String message) {
        return new CheckoutResponse(null, null, null, message);
    }

    /**
     * Check if this response represents a successful checkout initiation.
     *
     * @return true if checkout was successful
     */
    public boolean isSuccessful() {
        return orderId != null && checkoutUrl != null && !checkoutUrl.isBlank();
    }
}
