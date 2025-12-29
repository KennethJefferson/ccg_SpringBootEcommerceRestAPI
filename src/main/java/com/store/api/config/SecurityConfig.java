package com.store.api.config;

import com.store.api.common.SecurityRules;
import com.store.api.filters.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

/**
 * SecurityConfig - Spring Security configuration for REST API.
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
 * Architecture:
 * - Each feature package implements SecurityRules interface
 * - Spring auto-discovers all implementations via component scanning
 * - This class collects them and applies during security configuration
 *
 * Security Features:
 * - Stateless session management (JWT-based)
 * - CSRF disabled (not needed for stateless APIs)
 * - Feature-based authorization rules
 * - JWT authentication filter
 * - BCrypt password encoding
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    /**
     * Collection of feature-specific security rules.
     *
     * Lesson 102: "Now at runtime, Spring will initialize this list with instances
     * of classes that implement this interface. As long as those classes are marked
     * as beans. So make sure to apply the component annotation to all your implementations."
     *
     * Spring injects all beans implementing SecurityRules:
     * - ProductSecurityRules
     * - AuthSecurityRules
     * - CartSecurityRules
     * - UserSecurityRules
     * - AdminSecurityRules
     * - SwaggerSecurityRules
     * - PaymentSecurityRules
     */
    private final List<SecurityRules> featureSecurityRules;

    /**
     * Configure the security filter chain.
     *
     * Lesson 102: "After this refactoring, here we should have only one rule for
     * limiting any other requests to authenticated users."
     *
     * "So here we can iterate over feature security rules and call rule.configure
     * and pass c. That's one way, but we can also do it in a functional way.
     * So, we can call feature security rules dot for each and pass a lambda.
     * So we ask each feature to configure its own rules and then we restrict
     * any other requests to authenticated users."
     *
     * @param http HttpSecurity builder
     * @return Configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> {
                    // Lesson 102: "We ask each feature to configure its own rules"
                    featureSecurityRules.forEach(rule -> rule.configure(auth));

                    // Lesson 102: "Then we restrict any other requests to authenticated users"
                    auth
                            // Static resources
                            .requestMatchers("/", "/index.html", "/hello").permitAll()
                            .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
                            // All other requests require authentication
                            .anyRequest().authenticated();
                })
                .exceptionHandling(exceptions -> {
                    exceptions.authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                    );
                    exceptions.accessDeniedHandler((request, response, accessDeniedException) -> {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                    });
                })
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configure the authentication provider with user details service and password encoder.
     *
     * @return Configured AuthenticationProvider
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Expose the authentication manager bean.
     *
     * @param config AuthenticationConfiguration
     * @return AuthenticationManager
     * @throws Exception if configuration fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Configure BCrypt password encoder.
     *
     * BCrypt is recommended because:
     * - Includes salt automatically
     * - Configurable work factor (cost)
     * - Designed for password hashing (slow by design)
     *
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
