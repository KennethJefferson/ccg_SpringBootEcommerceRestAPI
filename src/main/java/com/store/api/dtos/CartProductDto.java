package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Compact product representation for cart responses.
 * Contains only essential product info needed for display.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartProductDto {

    private Long id;

    private String name;

    private BigDecimal price;
}
