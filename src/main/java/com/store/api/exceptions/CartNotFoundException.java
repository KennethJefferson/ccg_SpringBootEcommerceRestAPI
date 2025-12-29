package com.store.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

/**
 * Exception thrown when a cart is not found.
 *
 * As explained in lesson 74 (Checking Out):
 * "If cart doesn't exist, we should return a 400 error.
 * You might be wondering why we are not returning a 404 or not found error.
 * Here's the reason. This request is for initiating an action. We're initiating
 * the checkout action. This is like calling a function and cart id is an argument
 * to that function. Whenever we call a function and provide bad arguments,
 * the server should return a 400 error."
 *
 * And lesson 78 (Extracting a Service):
 * "If the cart doesn't exist, we don't want to return a response,
 * we should throw an exception. So here we throw a new cart not found exception."
 *
 * Note: This exception is used in different contexts:
 * - In checkout context, it returns 400 (bad request argument)
 * - In cart API context, it returns 404 (resource not found)
 *
 * The @ResponseStatus annotation automatically maps this exception
 * to the HTTP 404 status when thrown from a controller.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CartNotFoundException extends RuntimeException {

    /**
     * Default constructor with generic message.
     */
    public CartNotFoundException() {
        super("Cart not found");
    }

    /**
     * Constructor with cart ID (Long).
     *
     * @param id The cart ID that was not found
     */
    public CartNotFoundException(Long id) {
        super("Cart not found with id: " + id);
    }

    /**
     * Constructor with cart UUID.
     *
     * @param cartId The cart UUID that was not found
     */
    public CartNotFoundException(UUID cartId) {
        super("Cart not found: " + cartId);
    }

    /**
     * Constructor with custom message.
     *
     * @param message Custom error message
     */
    public CartNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause.
     *
     * @param message Error message
     * @param cause   Underlying cause
     */
    public CartNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
