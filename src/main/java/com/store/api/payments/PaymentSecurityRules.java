package com.store.api.payments;

import com.store.api.common.SecurityRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * PaymentSecurityRules - Security rules for payment/checkout endpoints.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "Similarly in the payment package we have payment security rules where we
 * allow post requests to our webhook endpoint."
 *
 * Security Rules:
 * - POST /checkout/webhook - Public (Stripe webhook callbacks)
 * - GET /checkout/success - Public (redirect after payment)
 * - GET /checkout/cancel - Public (redirect on cancel)
 *
 * Why webhook is public:
 * 1. Stripe needs to call our endpoint directly
 * 2. Authentication is done via signature verification
 * 3. Webhook secret provides security instead of JWT
 *
 * Lesson 103 - Registering the Webhook Endpoint with Stripe:
 * "The final step is registering our webhook endpoint with Stripe."
 */
@Component
public class PaymentSecurityRules implements SecurityRules {

    /**
     * Configure security rules for payment endpoints.
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                // Webhook must be public - Stripe calls it directly
                .requestMatchers(HttpMethod.POST, "/checkout/webhook").permitAll()
                // Redirect URLs after payment
                .requestMatchers(HttpMethod.GET, "/checkout/success").permitAll()
                .requestMatchers(HttpMethod.GET, "/checkout/cancel").permitAll()
                .requestMatchers(HttpMethod.GET, "/checkout/status").permitAll();
    }
}
