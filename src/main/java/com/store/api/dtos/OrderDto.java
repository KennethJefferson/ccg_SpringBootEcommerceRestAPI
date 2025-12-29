package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for order representation.
 * Contains order details, status, items, and totals.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

    private Long id;

    private String status;

    private LocalDateTime createdAt;

    private List<OrderItemDto> items;

    private BigDecimal totalPrice;

    private Integer totalItems;

    /**
     * Stripe payment intent ID (for client-side confirmation if needed)
     */
    private String paymentIntentId;
}
