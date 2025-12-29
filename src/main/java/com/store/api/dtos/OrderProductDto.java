package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Compact product representation for order responses.
 * Contains product info as it was at the time of purchase.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderProductDto {

    private Long id;

    private String name;

    private BigDecimal price;
}
