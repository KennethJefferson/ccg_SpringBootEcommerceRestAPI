package com.store.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when an order is not found.
 *
 * As explained in lesson 80 (Getting a Single Order):
 * "If the order doesn't exist, we should return a 404 error."
 * "We throw a new order not found exception. We built this exception
 * and put it in the exceptions package. This should extend runtime exception.
 * We can give this a constructor to give it a default message."
 *
 * The @ResponseStatus annotation automatically maps this exception
 * to the HTTP 404 status when thrown from a controller.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class OrderNotFoundException extends RuntimeException {

    /**
     * Default constructor with generic message.
     *
     * As explained in lesson 80:
     * "We can give this a constructor to give it a default message."
     */
    public OrderNotFoundException() {
        super("Order not found");
    }

    /**
     * Constructor with order ID.
     *
     * @param id The order ID that was not found
     */
    public OrderNotFoundException(Long id) {
        super("Order not found with id: " + id);
    }

    /**
     * Constructor with custom message.
     *
     * @param message Custom error message
     */
    public OrderNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructor with message and cause.
     *
     * @param message Error message
     * @param cause   Underlying cause
     */
    public OrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
