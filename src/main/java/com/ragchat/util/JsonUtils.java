package com.ragchat.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ragchat.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Utility class for JSON operations
 */
@Slf4j
public class JsonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final long MAX_CONTEXT_SIZE = 10 * 1024 * 1024; // 10 MB

    private JsonUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Calculate the size of JSON object in bytes
     */
    public static long calculateJsonSize(Map<String, Object> jsonObject) {
        if (jsonObject == null || jsonObject.isEmpty()) {
            return 0;
        }
        try {
            String jsonString = objectMapper.writeValueAsString(jsonObject);
            return jsonString.getBytes(StandardCharsets.UTF_8).length;
        } catch (JsonProcessingException e) {
            log.error("Error calculating JSON size", e);
            return 0;
        }
    }

    /**
     * Validate JSON format
     */
    public static boolean isValidJson(Map<String, Object> jsonObject) {
        if (jsonObject == null) {
            return true; // null is valid (optional field)
        }
        try {
            objectMapper.writeValueAsString(jsonObject);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * Check if JSON size exceeds maximum allowed size
     */
    public static boolean exceedsMaxSize(Map<String, Object> jsonObject) {
        long size = calculateJsonSize(jsonObject);
        return size > MAX_CONTEXT_SIZE;
    }

    /**
     * Get maximum allowed context size
     */
    public static long getMaxContextSize() {
        return MAX_CONTEXT_SIZE;
    }

    /**
     * Serialize object to JSON string
     */
    public static String toJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Invalid JSON object: " + e.getMessage());
        }
    }

    /**
     * Deserialize JSON string to Map
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> fromJsonString(String jsonString) {
        try {
            return objectMapper.readValue(jsonString, Map.class);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Invalid JSON string: " + e.getMessage());
        }
    }
}
