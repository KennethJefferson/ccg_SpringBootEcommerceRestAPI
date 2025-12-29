package com.store.api.auth;

import com.store.api.common.SecurityRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * AuthSecurityRules - Security rules for authentication endpoints.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "In the auth package we have auth security rules where we allow post requests
 * to the login and refresh endpoints."
 *
 * Security Rules:
 * - POST /auth/login - Public (users need to login)
 * - POST /auth/refresh - Public (refresh tokens)
 *
 * These endpoints must be publicly accessible because:
 * 1. Login - Users need to authenticate before they have a token
 * 2. Refresh - Token might be expired but refresh token is still valid
 */
@Component
public class AuthSecurityRules implements SecurityRules {

    /**
     * Configure security rules for authentication endpoints.
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                .requestMatchers("/auth/login", "/auth/refresh").permitAll();
    }
}
