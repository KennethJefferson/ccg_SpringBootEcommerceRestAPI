package com.store.api.admin;

import com.store.api.common.SecurityRules;
import com.store.api.entities.Role;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * AdminSecurityRules - Security rules for the admin endpoint.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "In the admin package we have admin security rules where we restrict access
 * to the admin endpoint."
 *
 * Security Rules:
 * - /admin/** - Admin role only
 *
 * Admin endpoints provide:
 * - Dashboard access
 * - User management
 * - Order management
 * - Analytics and reports
 *
 * All admin functionality requires ADMIN role.
 */
@Component
public class AdminSecurityRules implements SecurityRules {

    /**
     * Configure security rules for admin endpoint.
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.requestMatchers("/admin/**").hasRole(Role.ADMIN.name());
    }
}
