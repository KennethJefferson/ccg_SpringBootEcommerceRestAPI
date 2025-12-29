package com.store.api.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for adding an item to the cart.
 * Contains the product ID and optional quantity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddItemToCartRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    /**
     * Quantity to add (defaults to 1 if not specified)
     */
    @Positive(message = "Quantity must be positive")
    private Integer quantity = 1;

    public AddItemToCartRequest(Long productId) {
        this.productId = productId;
        this.quantity = 1;
    }
}
