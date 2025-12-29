package com.store.api.payments;

/**
 * PaymentException - General payment exception not tied to specific gateway.
 *
 * This exception is thrown when payment processing fails for any reason.
 * It provides a gateway-agnostic way to handle payment errors throughout
 * the application.
 *
 * Common scenarios:
 * - Payment declined by processor
 * - Invalid payment method
 * - Network/connectivity issues
 * - Configuration errors
 * - Webhook verification failures
 *
 * Design considerations:
 * - Extends RuntimeException for unchecked exception handling
 * - Supports cause chaining for debugging
 * - Abstracts underlying gateway-specific exceptions
 */
public class PaymentException extends RuntimeException {

    private final String errorCode;

    /**
     * Create a PaymentException with just a message.
     *
     * @param message Description of the payment error
     */
    public PaymentException(String message) {
        super(message);
        this.errorCode = "PAYMENT_ERROR";
    }

    /**
     * Create a PaymentException with a message and error code.
     *
     * @param message   Description of the payment error
     * @param errorCode Machine-readable error code
     */
    public PaymentException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Create a PaymentException with a message and underlying cause.
     *
     * @param message Description of the payment error
     * @param cause   The underlying exception that caused this error
     */
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "PAYMENT_ERROR";
    }

    /**
     * Create a PaymentException with message, error code, and cause.
     *
     * @param message   Description of the payment error
     * @param errorCode Machine-readable error code
     * @param cause     The underlying exception that caused this error
     */
    public PaymentException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Get the error code for this payment exception.
     *
     * Common error codes:
     * - PAYMENT_ERROR: Generic payment error
     * - CARD_DECLINED: Card was declined
     * - INSUFFICIENT_FUNDS: Not enough funds
     * - INVALID_CARD: Invalid card details
     * - EXPIRED_CARD: Card has expired
     * - PROCESSING_ERROR: Error during processing
     * - GATEWAY_UNAVAILABLE: Payment gateway unreachable
     * - WEBHOOK_VERIFICATION_FAILED: Webhook signature invalid
     *
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Create a PaymentException for a declined card.
     *
     * @param reason The reason for decline
     * @return PaymentException with CARD_DECLINED code
     */
    public static PaymentException cardDeclined(String reason) {
        return new PaymentException("Card declined: " + reason, "CARD_DECLINED");
    }

    /**
     * Create a PaymentException for insufficient funds.
     *
     * @return PaymentException with INSUFFICIENT_FUNDS code
     */
    public static PaymentException insufficientFunds() {
        return new PaymentException("Insufficient funds", "INSUFFICIENT_FUNDS");
    }

    /**
     * Create a PaymentException for gateway unavailable.
     *
     * @param cause The underlying cause
     * @return PaymentException with GATEWAY_UNAVAILABLE code
     */
    public static PaymentException gatewayUnavailable(Throwable cause) {
        return new PaymentException("Payment gateway is unavailable", "GATEWAY_UNAVAILABLE", cause);
    }

    /**
     * Create a PaymentException for webhook verification failure.
     *
     * @param message Details about the failure
     * @return PaymentException with WEBHOOK_VERIFICATION_FAILED code
     */
    public static PaymentException webhookVerificationFailed(String message) {
        return new PaymentException("Webhook verification failed: " + message, "WEBHOOK_VERIFICATION_FAILED");
    }

    /**
     * Create a PaymentException for configuration errors.
     *
     * @param message Details about the configuration issue
     * @return PaymentException with CONFIGURATION_ERROR code
     */
    public static PaymentException configurationError(String message) {
        return new PaymentException("Payment configuration error: " + message, "CONFIGURATION_ERROR");
    }
}
