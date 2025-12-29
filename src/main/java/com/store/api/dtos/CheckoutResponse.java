package com.store.api.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CheckoutResponse - DTO for checkout response.
 *
 * As explained in lesson 74 (Checking Out):
 * "If we hit the endpoint and the checkout is successful, we should get the order id
 * in the body of the response. Now, this is a temporary solution. In the next section
 * where we talk about payments, we're going to change the body of the response.
 * But for now, let's encapsulate this value inside a new DTO."
 *
 * Response body:
 * {
 *   "orderId": 123
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {

    /**
     * The ID of the created order.
     *
     * As explained in lesson 74:
     * "We add a field, long order id, and annotate it with data."
     */
    private Long orderId;
}
