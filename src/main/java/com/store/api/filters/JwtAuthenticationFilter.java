package com.store.api.filters;

import com.store.api.entities.Role;
import com.store.api.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JwtAuthenticationFilter - Custom filter to validate JWTs on each request.
 *
 * As explained in lesson 58 (Understanding Filters):
 * "A filter is a special class that runs before controllers and can inspect
 * or modify HTTP requests."
 *
 * As explained in lesson 59 (Implementing a Custom Filter to Validate JWTs):
 * "When a request comes in, we want to check if it includes a valid JSON web token.
 * If it does, we trust the user and allow access to protected resources.
 * And if not, we reject the request or treat it as unauthenticated."
 *
 * Role-based authentication (lesson 67):
 * "Before we create the authentication token, we call jwtService.getRoleFromToken.
 * We should pass the role of the user to the authentication token."
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Step 1: Extract the authorization header
        final String authHeader = request.getHeader("Authorization");

        // Step 2: Check if header exists and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract the token (remove "Bearer " prefix)
        final String jwt = authHeader.substring(7);

        try {
            // Step 4: Validate the token
            if (!jwtService.validateToken(jwt)) {
                filterChain.doFilter(request, response);
                return;
            }

            // Check if authentication already exists
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Step 5: Extract user info from token (lesson 61: user ID is subject)
            Long userId = jwtService.getUserIdFromToken(jwt);

            // Get the role from the token (lesson 67)
            Role role = jwtService.getRoleFromToken(jwt);

            // Step 6: Create authentication object
            // Lesson 67: prefix role with ROLE_
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userId,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
            );

            // Step 7: Attach request metadata
            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            // Step 8: Store in SecurityContextHolder
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            logger.debug("JWT validation failed: " + e.getMessage());
        }

        // Step 9: Pass to next filter
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return false;
    }
}
