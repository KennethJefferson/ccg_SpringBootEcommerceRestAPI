package com.store.api.payments;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

/**
 * WebhookRequest - Encapsulates webhook HTTP headers and payload.
 *
 * Lesson 90 - Refactoring the Webhook Logic:
 * "Instead of passing two parameters we can encapsulate these two parameters
 * inside an object... That's a better API design and it's more consistent
 * with the design of our service."
 *
 * This class abstracts the raw HTTP request data for webhook processing.
 * It allows the service layer to work with a clean interface without
 * knowing the specifics of HTTP headers or Stripe's signature format.
 *
 * Design Benefits:
 * - Encapsulation: Groups related data together
 * - Abstraction: Hides HTTP-specific details from services
 * - Testability: Easy to create test instances
 * - Flexibility: Can add more fields without changing method signatures
 *
 * Usage:
 * Controller receives raw HTTP request, creates WebhookRequest,
 * passes to service. Service extracts what it needs.
 */
@Getter
@AllArgsConstructor
public class WebhookRequest {

    /**
     * HTTP headers from the webhook request.
     *
     * Contains all headers including the signature header.
     * For Stripe, the signature is in "stripe-signature" header.
     *
     * Note: Spring normalizes header names to lowercase when injecting
     * via @RequestHeader Map<String, String>. This is important when
     * retrieving specific headers.
     */
    private final Map<String, String> headers;

    /**
     * The raw JSON payload from the webhook request.
     *
     * This is the complete request body as a string.
     * It must not be parsed before signature verification,
     * as the signature is computed on the raw string.
     */
    private final String payload;

    /**
     * Create a WebhookRequest with headers and payload.
     *
     * @param headers HTTP headers as key-value pairs
     * @param payload Raw JSON payload string
     * @return New WebhookRequest instance
     */
    public static WebhookRequest of(Map<String, String> headers, String payload) {
        return new WebhookRequest(headers, payload);
    }

    /**
     * Get a specific header value.
     *
     * @param headerName The header name (case-insensitive due to Spring normalization)
     * @return The header value, or null if not present
     */
    public String getHeader(String headerName) {
        if (headers == null) {
            return null;
        }
        // Spring normalizes headers to lowercase
        return headers.get(headerName.toLowerCase());
    }

    /**
     * Check if the request has a specific header.
     *
     * @param headerName The header name to check
     * @return true if the header is present
     */
    public boolean hasHeader(String headerName) {
        return getHeader(headerName) != null;
    }

    /**
     * Check if the payload is present and not empty.
     *
     * @return true if payload is not null or blank
     */
    public boolean hasPayload() {
        return payload != null && !payload.isBlank();
    }
}
