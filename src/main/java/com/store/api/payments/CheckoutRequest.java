package com.store.api.payments;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * CheckoutRequest - DTO for checkout request.
 *
 * Contains the information needed to initiate a checkout process.
 * The client sends this request when the user is ready to pay for
 * their shopping cart.
 *
 * Request Flow:
 * 1. Client collects cart ID
 * 2. Client sends POST /checkout with this DTO
 * 3. Server validates cart has items
 * 4. Server creates order from cart
 * 5. Server creates checkout session with payment gateway
 * 6. Server returns CheckoutResponse with payment URL
 *
 * Validation:
 * - cartId: Required, must be a valid UUID
 * - successUrl: Optional, defaults to configured URL
 * - cancelUrl: Optional, defaults to configured URL
 */
public record CheckoutRequest(
        /**
         * The UUID of the shopping cart to checkout.
         * This is the primary identifier used to locate the cart
         * and create an order from its contents.
         */
        @NotNull(message = "Cart ID is required")
        UUID cartId,

        /**
         * Optional URL to redirect to after successful payment.
         * If not provided, uses the default success URL from configuration.
         */
        String successUrl,

        /**
         * Optional URL to redirect to if payment is cancelled.
         * If not provided, uses the default cancel URL from configuration.
         */
        String cancelUrl
) {
    /**
     * Create a CheckoutRequest with just the cart ID.
     *
     * @param cartId The cart UUID
     * @return CheckoutRequest instance
     */
    public static CheckoutRequest forCart(UUID cartId) {
        return new CheckoutRequest(cartId, null, null);
    }

    /**
     * Create a CheckoutRequest with cart ID and redirect URLs.
     *
     * @param cartId     The cart UUID
     * @param successUrl URL for successful payment redirect
     * @param cancelUrl  URL for cancelled payment redirect
     * @return CheckoutRequest instance
     */
    public static CheckoutRequest withUrls(UUID cartId, String successUrl, String cancelUrl) {
        return new CheckoutRequest(cartId, successUrl, cancelUrl);
    }

    /**
     * Check if custom success URL is provided.
     *
     * @return true if successUrl is not null or blank
     */
    public boolean hasCustomSuccessUrl() {
        return successUrl != null && !successUrl.isBlank();
    }

    /**
     * Check if custom cancel URL is provided.
     *
     * @return true if cancelUrl is not null or blank
     */
    public boolean hasCustomCancelUrl() {
        return cancelUrl != null && !cancelUrl.isBlank();
    }
}
