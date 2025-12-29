package com.store.api.carts;

import com.store.api.common.SecurityRules;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * CartSecurityRules - Security rules for the carts endpoint.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "In carts package we have cart security rules where we allow all requests
 * to the carts endpoint so anonymous users can create and modify their shopping carts."
 *
 * Security Rules:
 * - /carts/** - Public access (all methods)
 *
 * Why carts are public:
 * 1. Anonymous shopping - Users can add items without logging in
 * 2. Guest checkout support - Cart persists via session/UUID
 * 3. Better UX - Reduces friction before purchase
 *
 * Cart security model:
 * - Each cart has a unique UUID
 * - Cart is identified by this UUID, not user session
 * - At checkout, cart is associated with authenticated user
 */
@Component
public class CartSecurityRules implements SecurityRules {

    /**
     * Configure security rules for carts endpoint.
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.requestMatchers("/carts/**").permitAll();
    }
}
