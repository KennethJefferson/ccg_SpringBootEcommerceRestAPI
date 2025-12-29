package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO for cart item representation.
 * Includes product details and calculated total price.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {

    private Long id;

    private CartProductDto product;

    private Integer quantity;

    private BigDecimal totalPrice;
}
