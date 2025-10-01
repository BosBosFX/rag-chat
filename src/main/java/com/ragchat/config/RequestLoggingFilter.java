package com.ragchat.config;

import com.ragchat.util.CorrelationIdGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to log incoming requests and add correlation ID to MDC
 */
@Component
@Slf4j
@Order(1) // Execute first to set up MDC
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String USER_ID_HEADER = "X-User-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        // Get or generate trace ID
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            traceId = CorrelationIdGenerator.generate();
        }

        // Get user ID from header if present
        String userId = request.getHeader(USER_ID_HEADER);

        // Add to MDC for logging
        MDC.put("traceId", traceId);
        if (userId != null && !userId.isBlank()) {
            MDC.put("userId", userId);
        }

        // Add trace ID to response header
        response.setHeader(TRACE_ID_HEADER, traceId);

        try {
            log.info("Incoming request: {} {} from {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getRemoteAddr());

            filterChain.doFilter(request, response);

            long duration = System.currentTimeMillis() - startTime;
            log.info("Request completed: {} {} - Status: {} - Duration: {}ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration);

        } finally {
            // Clean up MDC
            MDC.clear();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // Don't log actuator health checks to reduce noise
        return path.equals("/actuator/health");
    }
}
