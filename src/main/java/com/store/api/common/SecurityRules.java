package com.store.api.common;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

/**
 * SecurityRules - Interface for modular security configuration.
 *
 * Lesson 102 - Modularizing Security Rules:
 * "As our application grows, our security configuration is getting harder to manage.
 * Right now, all of our authorization rules are in one place and that's starting
 * to get a bit messy. So in this lesson I'm going to show you how we can clean
 * this up by modularizing our security rules."
 *
 * "Now that we have these feature packages in our application, we can have each
 * feature define its own rules."
 *
 * How it works:
 * 1. Each feature package implements this interface
 * 2. The implementation is annotated with @Component
 * 3. Spring auto-discovers all implementations
 * 4. SecurityConfig iterates over them and calls configure()
 *
 * Benefits:
 * - Encapsulation: Each feature owns its security rules
 * - Single Responsibility: One place per feature for security
 * - Maintainability: Easy to find and modify rules
 * - Extensibility: Adding new features doesn't bloat SecurityConfig
 *
 * Example implementation:
 * <pre>
 * {@code
 * @Component
 * public class ProductSecurityRules implements SecurityRules {
 *     @Override
 *     public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>
 *             .AuthorizationManagerRequestMatcherRegistry registry) {
 *         registry
 *             .requestMatchers(HttpMethod.GET, "/products/**").permitAll()
 *             .requestMatchers(HttpMethod.POST, "/products/**").hasRole("ADMIN");
 *     }
 * }
 * }
 * </pre>
 */
public interface SecurityRules {

    /**
     * Configure security rules for a feature.
     *
     * Lesson 102: "Now for the type of parameter, let's go back to our security config,
     * look where we call the authorize http requests method, we pass a lambda. Now look
     * at the type of this lambda. That's authorization http requests configurer."
     *
     * @param registry The authorization request matcher registry
     */
    void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry);
}
