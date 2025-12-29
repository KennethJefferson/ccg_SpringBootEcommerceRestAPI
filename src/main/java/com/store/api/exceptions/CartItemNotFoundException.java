package com.store.api.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a cart item is not found.
 *
 * As shown in lesson 42 - when updating a cart item,
 * if the product is not found in the cart, we return a 404 error
 * with a meaningful message.
 *
 * The @ResponseStatus annotation automatically maps this exception
 * to the HTTP 404 status when thrown from a controller.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CartItemNotFoundException extends RuntimeException {

    public CartItemNotFoundException() {
        super("Cart item not found");
    }

    public CartItemNotFoundException(Long productId) {
        super("Product with id " + productId + " was not found in the cart");
    }

    public CartItemNotFoundException(String message) {
        super(message);
    }

    public CartItemNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
