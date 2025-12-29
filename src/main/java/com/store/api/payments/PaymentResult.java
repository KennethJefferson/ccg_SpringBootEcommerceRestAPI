package com.store.api.payments;

import com.store.api.entities.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * PaymentResult - Result of parsing a webhook request.
 *
 * Lesson 90 - Refactoring the Webhook Logic:
 * "The whole purpose of these lines is to take a webhook request and return
 * a new object that has the order ID and the payment status. We can
 * encapsulate these fields inside a new class like PaymentResult."
 *
 * This class provides a gateway-agnostic representation of a payment
 * outcome. It bridges the gap between payment gateway-specific events
 * (like Stripe's payment_intent.succeeded) and our application's
 * domain model (OrderStatus).
 *
 * Design Pattern: Adapter Pattern
 * - Converts external payment gateway responses to internal domain objects
 * - Isolates the service layer from gateway-specific details
 * - Enables easy switching between payment providers
 *
 * Usage Flow:
 * 1. Webhook received from payment gateway
 * 2. PaymentGateway.parseWebhookRequest() processes it
 * 3. Returns Optional<PaymentResult> - empty if event not relevant
 * 4. Service uses PaymentResult to update order status
 */
@Getter
@AllArgsConstructor
public class PaymentResult {

    /**
     * The ID of the order associated with this payment.
     *
     * This is extracted from the metadata that was sent to the
     * payment gateway when creating the checkout session.
     */
    private final Long orderId;

    /**
     * The resulting payment status.
     *
     * Maps gateway-specific statuses to our OrderStatus enum:
     * - payment_intent.succeeded -> PAID
     * - payment_intent.payment_failed -> FAILED
     */
    private final OrderStatus paymentStatus;

    /**
     * Create a PaymentResult for a successful payment.
     *
     * @param orderId The order ID
     * @return PaymentResult with PAID status
     */
    public static PaymentResult paid(Long orderId) {
        return new PaymentResult(orderId, OrderStatus.PAID);
    }

    /**
     * Create a PaymentResult for a failed payment.
     *
     * @param orderId The order ID
     * @return PaymentResult with FAILED status
     */
    public static PaymentResult failed(Long orderId) {
        return new PaymentResult(orderId, OrderStatus.FAILED);
    }

    /**
     * Create a PaymentResult with a specific status.
     *
     * @param orderId The order ID
     * @param status  The payment status
     * @return PaymentResult instance
     */
    public static PaymentResult of(Long orderId, OrderStatus status) {
        return new PaymentResult(orderId, status);
    }

    /**
     * Check if this result represents a successful payment.
     *
     * @return true if payment status is PAID
     */
    public boolean isSuccessful() {
        return paymentStatus == OrderStatus.PAID;
    }

    /**
     * Check if this result represents a failed payment.
     *
     * @return true if payment status is FAILED
     */
    public boolean isFailed() {
        return paymentStatus == OrderStatus.FAILED;
    }

    @Override
    public String toString() {
        return "PaymentResult{orderId=" + orderId + ", status=" + paymentStatus + "}";
    }
}
