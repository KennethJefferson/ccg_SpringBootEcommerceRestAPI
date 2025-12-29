package com.store.api.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * LoggingFilter - Filter for logging HTTP requests and responses.
 *
 * As explained in lesson 58 (Understanding Filters):
 * "A filter is a special class that runs before controllers and can inspect
 * or modify HTTP requests. Essentially it's a way of intercepting every HTTP
 * request before it reaches a controller."
 *
 * Use cases for filters:
 * - Check for authentication
 * - Log incoming requests
 * - Modify headers
 * - Block suspicious traffic
 *
 * As demonstrated in the lesson:
 * "This class should extend OncePerRequestFilter and this ensures that our
 * filter gets called once per request."
 *
 * Filter chain flow:
 * 1. Request comes in
 * 2. Filter logs the request URI
 * 3. Filter passes control to next filter via filterChain.doFilter()
 * 4. Request goes through more filters and eventually hits the controller
 * 5. Controller returns a response
 * 6. Response comes back through the filter chain
 * 7. Filter can inspect/modify the response
 *
 * As explained:
 * "We can pass control to the next filter in the chain by calling
 * filterChain.doFilter(). So we pass the request and response,
 * this request will go through a bunch of filters and eventually
 * it will hit our controller."
 */
@Component
@Slf4j
@Order(1) // Run early in the filter chain
public class LoggingFilter extends OncePerRequestFilter {

    /**
     * Filter incoming requests and log details.
     *
     * As shown in the transcript:
     * "Here we can print a message, we can print information about the request,
     * so we can get the URI of the request and print it on the terminal.
     * Then we can pass control to the next filter in the chain."
     *
     * @param request     The HTTP request
     * @param response    The HTTP response
     * @param filterChain The filter chain
     * @throws ServletException if a servlet error occurs
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Log the incoming request
        // As shown: "We can get the URI of the request and print it on the terminal"
        String uri = request.getRequestURI();
        String method = request.getMethod();

        log.debug("Incoming request: {} {}", method, uri);

        long startTime = System.currentTimeMillis();

        // Pass control to the next filter in the chain
        // As explained: "This request will go through a bunch of filters
        // and eventually it will hit our controller"
        filterChain.doFilter(request, response);

        // After the controller returns a response, we can inspect it
        // As explained: "At this point, we can inspect and potentially modify the response.
        // For this demo, let's just print the status of the response on the terminal."
        long duration = System.currentTimeMillis() - startTime;
        int status = response.getStatus();

        log.debug("Response: {} {} - Status: {} - Duration: {}ms",
                method, uri, status, duration);
    }

    /**
     * Determine if this filter should be skipped for certain requests.
     *
     * Skip logging for static resources and actuator endpoints
     * to reduce noise in the logs.
     *
     * @param request The HTTP request
     * @return true if the filter should be skipped
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Skip static resources
        if (path.startsWith("/css/") ||
            path.startsWith("/js/") ||
            path.startsWith("/images/") ||
            path.startsWith("/favicon.ico")) {
            return true;
        }

        // Skip actuator endpoints
        if (path.startsWith("/actuator/")) {
            return true;
        }

        return false;
    }
}
