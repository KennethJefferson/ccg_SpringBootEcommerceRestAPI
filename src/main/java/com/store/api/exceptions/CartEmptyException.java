package com.store.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

/**
 * Exception thrown when attempting to checkout with an empty cart.
 *
 * As explained in lesson 74 (Checking Out):
 * "If the cart is empty, again, we should return a 400 error."
 *
 * And lesson 78 (Extracting a Service):
 * "Instead of returning an error, we want to throw an exception.
 * So throw new cart empty exception. We don't have this exception yet
 * but we can create it right here."
 *
 * The @ResponseStatus annotation automatically maps this exception
 * to the HTTP 400 status when thrown from a controller.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class CartEmptyException extends RuntimeException {

    /**
     * Default constructor with generic message.
     *
     * As explained in lesson 78:
     * "We can give this a constructor to give it a default message."
     */
    public CartEmptyException() {
        super("Cart is empty");
    }

    /**
     * Constructor with cart UUID.
     *
     * @param cartId The cart UUID that is empty
     */
    public CartEmptyException(UUID cartId) {
        super("Cart is empty: " + cartId);
    }

    /**
     * Constructor with custom message.
     *
     * @param message Custom error message
     */
    public CartEmptyException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause.
     *
     * @param message Error message
     * @param cause   Underlying cause
     */
    public CartEmptyException(String message, Throwable cause) {
        super(message, cause);
    }
}
