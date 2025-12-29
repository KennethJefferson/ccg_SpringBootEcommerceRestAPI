package com.store.api.payments;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * StripeConfig - Stripe configuration with @PostConstruct initialization.
 *
 * This configuration class initializes the Stripe SDK with the API key
 * from application configuration. The initialization happens once at
 * application startup using @PostConstruct.
 *
 * Configuration Properties:
 * - stripe.api-key: Your Stripe secret API key (sk_test_xxx or sk_live_xxx)
 * - stripe.webhook-secret: Secret for verifying webhook signatures (whsec_xxx)
 * - stripe.success-url: Default URL for successful payments
 * - stripe.cancel-url: Default URL for cancelled payments
 *
 * Security Notes:
 * - API keys should NEVER be committed to source control
 * - Use environment variables: STRIPE_API_KEY, STRIPE_WEBHOOK_SECRET
 * - Test mode uses sk_test_xxx keys
 * - Production uses sk_live_xxx keys
 *
 * Environment Setup:
 * Development: Add to .env file
 *   STRIPE_API_KEY=sk_test_xxxxxxxxxxxxx
 *   STRIPE_WEBHOOK_SECRET=whsec_xxxxxxxxxxxxx
 *
 * Production: Set as environment variables in deployment platform
 *
 * Stripe Dashboard:
 * - API Keys: https://dashboard.stripe.com/apikeys
 * - Webhooks: https://dashboard.stripe.com/webhooks
 */
@Configuration
public class StripeConfig {

    private static final Logger log = LoggerFactory.getLogger(StripeConfig.class);

    /**
     * Stripe secret API key.
     * Format: sk_test_xxx (test mode) or sk_live_xxx (production)
     */
    @Value("${stripe.api-key:}")
    private String apiKey;

    /**
     * Stripe webhook signing secret.
     * Used to verify that webhook events are genuinely from Stripe.
     * Format: whsec_xxx
     */
    @Value("${stripe.webhook-secret:}")
    private String webhookSecret;

    /**
     * Default success URL for checkout redirects.
     * Customer is redirected here after successful payment.
     */
    @Value("${stripe.success-url:http://localhost:8080/checkout/success}")
    private String successUrl;

    /**
     * Default cancel URL for checkout redirects.
     * Customer is redirected here if they cancel payment.
     */
    @Value("${stripe.cancel-url:http://localhost:8080/checkout/cancel}")
    private String cancelUrl;

    /**
     * Currency for payments.
     * Default: USD (US Dollars)
     */
    @Value("${stripe.currency:usd}")
    private String currency;

    /**
     * Initialize Stripe API with the configured API key.
     *
     * This method is called automatically after the bean is constructed
     * and dependencies are injected. It sets the global Stripe API key
     * used by all Stripe SDK calls.
     *
     * Stripe API version is set automatically by the SDK, but you can
     * override it if needed for specific API features.
     */
    @PostConstruct
    public void init() {
        if (isConfigured()) {
            Stripe.apiKey = apiKey;
            log.info("Stripe API initialized successfully");
            log.debug("Using Stripe API version: {}", Stripe.API_VERSION);
        } else {
            log.warn("Stripe API key not configured. Payment processing will be unavailable.");
            log.warn("Set STRIPE_API_KEY environment variable or stripe.api-key in application.yaml");
        }
    }

    /**
     * Check if Stripe is properly configured.
     *
     * @return true if API key is set and not empty
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Check if webhook secret is configured.
     *
     * @return true if webhook secret is set and not empty
     */
    public boolean isWebhookConfigured() {
        return webhookSecret != null && !webhookSecret.isBlank();
    }

    /**
     * Get the API key (for internal use only).
     *
     * @return The Stripe API key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Get the webhook secret for signature verification.
     *
     * @return The webhook signing secret
     */
    public String getWebhookSecret() {
        return webhookSecret;
    }

    /**
     * Get the default success URL.
     *
     * @return URL for successful payment redirects
     */
    public String getSuccessUrl() {
        return successUrl;
    }

    /**
     * Get the default cancel URL.
     *
     * @return URL for cancelled payment redirects
     */
    public String getCancelUrl() {
        return cancelUrl;
    }

    /**
     * Get the configured currency.
     *
     * @return ISO currency code (e.g., "usd")
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Check if we're using test mode.
     *
     * @return true if using test API key (sk_test_xxx)
     */
    public boolean isTestMode() {
        return apiKey != null && apiKey.startsWith("sk_test_");
    }

    /**
     * Check if we're using live mode.
     *
     * @return true if using live API key (sk_live_xxx)
     */
    public boolean isLiveMode() {
        return apiKey != null && apiKey.startsWith("sk_live_");
    }
}
