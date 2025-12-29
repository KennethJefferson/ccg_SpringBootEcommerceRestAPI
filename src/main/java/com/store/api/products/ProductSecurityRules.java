package com.store.api.products;

import com.store.api.common.SecurityRules;
import com.store.api.entities.Role;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

/**
 * ProductSecurityRules - Security rules for the products endpoint.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "For example, we can go to our products package and add a new class called
 * product security rules. This class should implement the security rules interface."
 *
 * "Here we annotate this with components, so Spring can create instances of this
 * at runtime. Now in this method we're going to add all the rules for configuring
 * the products endpoint."
 *
 * Security Rules:
 * - GET /products/** - Public access (anyone can browse products)
 * - POST /products/** - Admin only (create products)
 * - PUT /products/** - Admin only (update products)
 * - DELETE /products/** - Admin only (delete products)
 *
 * Lesson 101 covered why these rules are needed:
 * "If we hit the products endpoint, we get a 401 error, because this endpoint
 * is restricted to authenticated users. So let's revisit our security rules."
 */
@Component
public class ProductSecurityRules implements SecurityRules {

    /**
     * Configure security rules for products endpoint.
     *
     * Lesson 102: "So we go to our security config and grab these four lines
     * for configuring the products endpoint. Cut and paste it right here."
     *
     * @param registry The authorization request matcher registry
     */
    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                // Lesson 101: "Allow get requests to the products endpoint, including the children"
                .requestMatchers(HttpMethod.GET, "/products/**").permitAll()
                // Lesson 101: "All the other operations like creating a product, updating it,
                // or deleting it, these operations should be restricted to admins."
                .requestMatchers(HttpMethod.POST, "/products/**").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.PUT, "/products/**").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, "/products/**").hasRole(Role.ADMIN.name());
    }
}
