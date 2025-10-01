package com.ragchat.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Configuration for rate limiting using Bucket4j
 */
@Configuration
@RequiredArgsConstructor
public class RateLimitConfig {

    private final ApiKeyProperties apiKeyProperties;

    // In-memory bucket storage per API key
    private final Map<String, Bucket> bucketCache = new ConcurrentHashMap<>();

    /**
     * Get or create a bucket for an API key
     */
    public Bucket resolveBucket(String apiKey) {
        return bucketCache.computeIfAbsent(apiKey, this::createBucket);
    }

    /**
     * Create a new bucket with rate limit based on API key configuration
     */
    private Bucket createBucket(String apiKey) {
        Integer rateLimit = apiKeyProperties.getRateLimitForKey(apiKey);

        // Create bandwidth: capacity = rate limit, refill = same amount per minute
        Bandwidth bandwidth = Bandwidth.classic(
                rateLimit,
                Refill.intervally(rateLimit, Duration.ofMinutes(1)));

        return Bucket.builder()
                .addLimit(bandwidth)
                .build();
    }

    /**
     * Check if request is allowed (consumes 1 token)
     */
    public boolean tryConsume(String apiKey) {
        Bucket bucket = resolveBucket(apiKey);
        return bucket.tryConsume(1);
    }

    /**
     * Get available tokens for an API key
     */
    public long getAvailableTokens(String apiKey) {
        Bucket bucket = resolveBucket(apiKey);
        return bucket.getAvailableTokens();
    }
}
