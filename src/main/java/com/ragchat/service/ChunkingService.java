package com.ragchat.service;

import com.ragchat.model.TextChunk;
import java.util.List;

/**
 * Service for chunking documents into smaller text segments.
 *
 * <p>
 * Splits large documents into manageable chunks for embedding and vector
 * search. Implements
 * overlapping windows to maintain context across chunk boundaries.
 */
public interface ChunkingService {

    /**
     * Chunk text into smaller segments with overlap.
     *
     * @param text the text to chunk.
     * @return list of text chunks.
     */
    List<TextChunk> chunkText(String text);

    /**
     * Chunk text with custom size and overlap.
     *
     * @param text      the text to chunk.
     * @param chunkSize target size for each chunk in characters.
     * @param overlap   number of overlapping characters between chunks.
     * @return list of text chunks.
     */
    List<TextChunk> chunkText(String text, int chunkSize, int overlap);

    /**
     * Estimate token count for text.
     *
     * <p>
     * Uses a simple heuristic: 1 token ≈ 4 characters (average for English text).
     *
     * @param text the text to estimate.
     * @return estimated token count.
     */
    int estimateTokenCount(String text);
}
