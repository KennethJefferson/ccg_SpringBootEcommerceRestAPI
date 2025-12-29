package com.store.api.users;

import com.store.api.common.SecurityRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * UserSecurityRules - Security rules for the users endpoint.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "Similarly in... user security rules where we allow post requests to the
 * user's endpoint so anonymous users can register."
 *
 * Security Rules:
 * - POST /users - Public (user registration)
 * - GET /users/** - Authenticated (view profile)
 * - PUT /users/** - Authenticated (update profile)
 * - DELETE /users/** - Authenticated (delete account)
 *
 * Registration is public because:
 * - New users don't have credentials yet
 * - Must be able to create an account without authentication
 */
@Component
public class UserSecurityRules implements SecurityRules {

    /**
     * Configure security rules for users endpoint.
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.requestMatchers(HttpMethod.POST, "/users").permitAll();
    }
}
