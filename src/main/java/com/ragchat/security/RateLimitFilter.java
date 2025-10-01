package com.ragchat.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ragchat.config.RateLimitConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Filter to enforce rate limiting on API requests
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(2) // Execute after ApiKeyAuthenticationFilter
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String API_KEY_ATTRIBUTE = "apiKey";

    private final RateLimitConfig rateLimitConfig;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String apiKey = (String) request.getAttribute(API_KEY_ATTRIBUTE);

        if (apiKey != null) {
            // Try to consume a token from the bucket
            if (!rateLimitConfig.tryConsume(apiKey)) {
                // Rate limit exceeded
                log.warn("Rate limit exceeded for API key: {}...", apiKey.substring(0, Math.min(10, apiKey.length())));

                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setHeader("Retry-After", "60"); // Retry after 60 seconds

                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", Instant.now().toString());
                errorResponse.put("status", HttpStatus.TOO_MANY_REQUESTS.value());
                errorResponse.put("error", "Too Many Requests");
                errorResponse.put("message", "Rate limit exceeded. Please try again later.");
                errorResponse.put("path", request.getRequestURI());

                response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                return;
            }

            // Add rate limit headers to response
            long availableTokens = rateLimitConfig.getAvailableTokens(apiKey);
            response.setHeader("X-RateLimit-Remaining", String.valueOf(availableTokens));
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Don't rate limit actuator endpoints and swagger
        return path.startsWith("/actuator") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs");
    }
}
