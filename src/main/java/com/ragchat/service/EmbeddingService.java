package com.ragchat.service;

import java.util.List;

/**
 * Service for generating text embeddings using Hugging Face models.
 *
 * <p>
 * Converts text into vector representations for semantic similarity search.
 */
public interface EmbeddingService {

    /**
     * Generate embedding for a single text.
     *
     * @param text the text to embed.
     * @return 384-dimensional embedding vector.
     */
    float[] embed(String text);

    /**
     * Generate embeddings for multiple texts in batch.
     *
     * <p>
     * More efficient than calling embed() multiple times.
     *
     * @param texts list of texts to embed.
     * @return list of embedding vectors.
     */
    List<float[]> embedBatch(List<String> texts);

    /**
     * Get the embedding dimension.
     *
     * @return embedding vector dimension (384).
     */
    int getEmbeddingDimension();

    /**
     * Check if the embedding service is available.
     *
     * @return true if Hugging Face API is accessible, false otherwise.
     */
    boolean isAvailable();
}
