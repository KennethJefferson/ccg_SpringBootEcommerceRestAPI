package com.store.api.common;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * SwaggerSecurityRules - Security rules for Swagger/OpenAPI documentation.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "In the common package we have swagger security rules so we have encapsulated
 * all the swagger rules in one place. If tomorrow swagger decides to change their
 * endpoints, there is a single place we have to modify. We only have to modify
 * this class."
 *
 * Lesson 101: "If you have paid close attention, after we implemented security,
 * we lost access to our Swagger UI. So here we need to add three more rules
 * so we can access Swagger."
 *
 * Security Rules:
 * - GET /swagger-ui/** - Public (Swagger UI resources)
 * - GET /swagger-ui.html - Public (Swagger UI entry point)
 * - GET /v3/api-docs/** - Public (OpenAPI spec JSON)
 *
 * Why Swagger is public:
 * - API documentation should be accessible for developers
 * - Swagger UI is a read-only interface
 * - In production, you might want to restrict this to internal networks
 */
@Component
public class SwaggerSecurityRules implements SecurityRules {

    /**
     * Configure security rules for Swagger documentation endpoints.
     *
     * Lesson 101: "Make sure to spell it properly."
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                .requestMatchers(HttpMethod.GET, "/swagger-ui/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/swagger-ui.html").permitAll()
                .requestMatchers(HttpMethod.GET, "/v3/api-docs/**").permitAll()
                .requestMatchers("/api-docs/**").permitAll();
    }
}
