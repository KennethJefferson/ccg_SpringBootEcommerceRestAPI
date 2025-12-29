package com.store.api.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * CheckoutRequest - DTO for initiating checkout.
 *
 * As explained in lesson 74 (Checking Out):
 * "When hitting this endpoint, we should include the cart id in the body of the request.
 * So we should encapsulate this inside a new DTO."
 *
 * Request body:
 * {
 *   "cartId": "550e8400-e29b-41d4-a716-446655440000"
 * }
 *
 * Validation:
 * - cartId is required (cannot be null)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {

    /**
     * The cart ID to checkout.
     *
     * As explained in lesson 74:
     * "We give it a field, private, uuid, cart id.
     * We annotate it with data and also add our validation annotations.
     * In this case not null. Let's also give it a message like cart id is required."
     */
    @NotNull(message = "Cart ID is required")
    private UUID cartId;
}
