package com.ragchat.util;

import java.util.UUID;

/**
 * Utility class to generate unique correlation/trace IDs for request tracking
 */
public class CorrelationIdGenerator {

    private CorrelationIdGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Generate a new correlation ID using UUID
     */
    public static String generate() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate a short correlation ID (first 8 characters of UUID)
     */
    public static String generateShort() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
