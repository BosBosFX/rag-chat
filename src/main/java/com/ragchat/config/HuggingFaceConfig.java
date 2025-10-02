package com.ragchat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Hugging Face Inference API.
 *
 * <p>
 * Configures the connection to Hugging Face's hosted inference API for
 * embeddings and LLM
 * generation. Binds properties from application.yml with prefix "huggingface".
 */
@Configuration
@ConfigurationProperties(prefix = "huggingface")
@Data
public class HuggingFaceConfig {

    /** Hugging Face API key for authentication. */
    private String apiKey;

    /** Base URL for Hugging Face Inference API. */
    private String inferenceEndpoint = "https://api-inference.huggingface.co/models";

    /** Model name for text embeddings (384 dimensions). */
    private String embeddingModel = "sentence-transformers/all-MiniLM-L6-v2";

    /** Model name for text generation (LLM). */
    private String llmModel = "mistralai/Mistral-7B-Instruct-v0.1";

    /** Expected dimension of embedding vectors. */
    private int embeddingDimension = 384;

    /** Maximum number of tokens to generate in LLM responses. */
    private int maxTokens = 512;

    /** Temperature for LLM generation (0.0 = deterministic, 1.0 = creative). */
    private double temperature = 0.7;

    /** Timeout in seconds for API requests. */
    private int timeoutSeconds = 30;

    /**
     * Get the full URL for the embedding model.
     *
     * @return complete API endpoint URL for embeddings.
     */
    public String getEmbeddingModelUrl() {
        return inferenceEndpoint + "/" + embeddingModel;
    }

    /**
     * Get the full URL for the LLM model.
     *
     * @return complete API endpoint URL for text generation.
     */
    public String getLlmModelUrl() {
        return inferenceEndpoint + "/" + llmModel;
    }

    /**
     * Validate that required properties are set.
     *
     * @throws IllegalStateException if API key is missing.
     */
    public void validate() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Hugging Face API key is required. Set 'huggingface.api-key' property.");
        }
        if (embeddingDimension != 384) {
            throw new IllegalStateException(
                    "Embedding dimension must be 384 to match database schema. Current: "
                            + embeddingDimension);
        }
    }
}
