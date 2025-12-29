package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * DTO for order item representation.
 * Contains product snapshot and quantity information.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDto {

    private Long id;

    private OrderProductDto product;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalPrice;
}
