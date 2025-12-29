package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * DTO for cart representation.
 * Contains cart items list and calculated total price.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartDto {

    private UUID id;

    private List<CartItemDto> items;

    private BigDecimal totalPrice;

    private Integer totalItems;
}
