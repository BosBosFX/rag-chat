package com.ragchat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for API keys
 */
@Configuration
@ConfigurationProperties(prefix = "api")
@Data
public class ApiKeyProperties {

    private List<ApiKeyConfig> keys = new ArrayList<>();

    /**
     * Individual API key configuration
     */
    @Data
    public static class ApiKeyConfig {
        private String key;
        private String description;
        private Integer rateLimit;
    }

    /**
     * Validate if an API key exists
     */
    public boolean isValidApiKey(String apiKey) {
        return keys.stream()
                .anyMatch(config -> config.getKey().equals(apiKey));
    }

    /**
     * Get API key configuration by key
     */
    public ApiKeyConfig getApiKeyConfig(String apiKey) {
        return keys.stream()
                .filter(config -> config.getKey().equals(apiKey))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get rate limit for an API key (requests per minute)
     */
    public Integer getRateLimitForKey(String apiKey) {
        ApiKeyConfig config = getApiKeyConfig(apiKey);
        return config != null ? config.getRateLimit() : 100; // default 100
    }
}
