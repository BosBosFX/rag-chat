package com.ragchat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for RAG (Retrieval-Augmented Generation) system.
 *
 * <p>
 * Configures document chunking, vector retrieval, and response generation
 * settings. Binds
 * properties from application.yml with prefix "rag".
 */
@Configuration
@ConfigurationProperties(prefix = "rag")
@Data
public class RagConfig {

    /** Document chunking configuration. */
    private ChunkingConfig chunking = new ChunkingConfig();

    /** Vector retrieval configuration. */
    private RetrievalConfig retrieval = new RetrievalConfig();

    /** Response generation configuration. */
    private GenerationConfig generation = new GenerationConfig();

    /** Configuration for document chunking. */
    @Data
    public static class ChunkingConfig {
        /** Target size for each chunk in characters. */
        private int chunkSize = 500;

        /** Number of overlapping characters between chunks. */
        private int chunkOverlap = 50;

        /** Minimum chunk size in characters. */
        private int minChunkSize = 100;

        /**
         * Validate chunking configuration.
         *
         * @throws IllegalStateException if configuration is invalid.
         */
        public void validate() {
            if (chunkSize <= 0) {
                throw new IllegalStateException("Chunk size must be positive. Current: " + chunkSize);
            }
            if (chunkOverlap < 0) {
                throw new IllegalStateException(
                        "Chunk overlap must be non-negative. Current: " + chunkOverlap);
            }
            if (chunkOverlap >= chunkSize) {
                throw new IllegalStateException(
                        "Chunk overlap must be less than chunk size. Overlap: "
                                + chunkOverlap
                                + ", Size: "
                                + chunkSize);
            }
            if (minChunkSize <= 0 || minChunkSize > chunkSize) {
                throw new IllegalStateException(
                        "Min chunk size must be positive and <= chunk size. Current: " + minChunkSize);
            }
        }
    }

    /** Configuration for vector retrieval. */
    @Data
    public static class RetrievalConfig {
        /** Number of top similar chunks to retrieve. */
        private int topKResults = 3;

        /** Minimum similarity score threshold (0.0 to 1.0). */
        private double similarityThreshold = 0.7;

        /** Maximum total length of context in characters. */
        private int maxContextLength = 2000;

        /**
         * Validate retrieval configuration.
         *
         * @throws IllegalStateException if configuration is invalid.
         */
        public void validate() {
            if (topKResults <= 0) {
                throw new IllegalStateException("Top K results must be positive. Current: " + topKResults);
            }
            if (similarityThreshold < 0.0 || similarityThreshold > 1.0) {
                throw new IllegalStateException(
                        "Similarity threshold must be between 0.0 and 1.0. Current: " + similarityThreshold);
            }
            if (maxContextLength <= 0) {
                throw new IllegalStateException(
                        "Max context length must be positive. Current: " + maxContextLength);
            }
        }
    }

    /** Configuration for response generation. */
    @Data
    public static class GenerationConfig {
        /** Maximum tokens to generate in response. */
        private int maxTokens = 500;

        /** Temperature for generation (0.0 = deterministic, 1.0 = creative). */
        private double temperature = 0.7;

        /** Whether to include source references in response. */
        private boolean includeSources = true;

        /**
         * Validate generation configuration.
         *
         * @throws IllegalStateException if configuration is invalid.
         */
        public void validate() {
            if (maxTokens <= 0) {
                throw new IllegalStateException("Max tokens must be positive. Current: " + maxTokens);
            }
            if (temperature < 0.0 || temperature > 2.0) {
                throw new IllegalStateException(
                        "Temperature must be between 0.0 and 2.0. Current: " + temperature);
            }
        }
    }

    /**
     * Validate all RAG configuration sections.
     *
     * @throws IllegalStateException if any configuration is invalid.
     */
    public void validate() {
        chunking.validate();
        retrieval.validate();
        generation.validate();
    }
}
