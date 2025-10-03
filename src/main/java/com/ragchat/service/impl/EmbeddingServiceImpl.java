package com.ragchat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ragchat.config.HuggingFaceConfig;
import com.ragchat.service.EmbeddingService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

/**
 * Implementation of EmbeddingService using Hugging Face Inference API.
 *
 * <p>
 * Generates 384-dimensional embeddings using
 * sentence-transformers/all-MiniLM-L6-v2 model.
 */
@Service
@Slf4j
public class EmbeddingServiceImpl implements EmbeddingService {

    private final HuggingFaceConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public EmbeddingServiceImpl(HuggingFaceConfig config) {
        this.config = config;
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
                .writeTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        // Validate configuration on startup
        config.validate();
        log.info(
                "EmbeddingService initialized with model: {} ({}D)",
                config.getEmbeddingModel(),
                config.getEmbeddingDimension());
    }

    @Override
    public float[] embed(String text) {
        if (text == null || text.trim().isEmpty()) {
            log.warn("Attempted to embed null or empty text");
            return new float[config.getEmbeddingDimension()];
        }

        try {
            // Build request body
            String requestBody = objectMapper.writeValueAsString(new EmbedRequest(text));

            Request request = new Request.Builder()
                    .url(config.getEmbeddingModelUrl())
                    .addHeader("Authorization", "Bearer " + config.getApiKey())
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, JSON))
                    .build();

            // Execute request
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("Hugging Face API error: {} - {}", response.code(), response.message());
                    throw new RuntimeException(
                            "Failed to generate embedding: " + response.code() + " " + response.message());
                }

                String responseBody = response.body().string();
                return parseEmbeddingResponse(responseBody);
            }

        } catch (IOException e) {
            log.error("Error calling Hugging Face API", e);
            throw new RuntimeException("Failed to generate embedding: " + e.getMessage(), e);
        }
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        List<float[]> embeddings = new ArrayList<>();

        for (String text : texts) {
            embeddings.add(embed(text));
            // Small delay to avoid rate limiting
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted during batch embedding");
            }
        }

        log.debug("Generated {} embeddings in batch", embeddings.size());
        return embeddings;
    }

    @Override
    public int getEmbeddingDimension() {
        return config.getEmbeddingDimension();
    }

    @Override
    public boolean isAvailable() {
        try {
            // Try to embed a simple test string
            embed("test");
            return true;
        } catch (Exception e) {
            log.warn("Embedding service is not available: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Parse the embedding response from Hugging Face API.
     *
     * @param responseBody the JSON response.
     * @return embedding vector.
     * @throws IOException if parsing fails.
     */
    private float[] parseEmbeddingResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);

        // Response format: array of floats or nested array [[...]]
        if (root.isArray()) {
            // Handle both formats: [0.1, 0.2, ...] or [[0.1, 0.2, ...]]
            JsonNode embeddingNode = root.size() == 1 && root.get(0).isArray() ? root.get(0) : root;

            float[] embedding = new float[embeddingNode.size()];
            for (int i = 0; i < embeddingNode.size(); i++) {
                embedding[i] = (float) embeddingNode.get(i).asDouble();
            }

            // Validate dimension
            if (embedding.length != config.getEmbeddingDimension()) {
                log.warn(
                        "Embedding dimension mismatch: expected {}, got {}",
                        config.getEmbeddingDimension(),
                        embedding.length);
            }

            return embedding;
        } else {
            throw new IOException("Unexpected response format: " + responseBody);
        }
    }

    /** Request DTO for Hugging Face embedding API. */
    private static class EmbedRequest {
        public String inputs;

        public EmbedRequest(String text) {
            this.inputs = text;
        }
    }
}
