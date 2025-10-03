package com.ragchat.service.impl;

import com.ragchat.config.RagConfig;
import com.ragchat.model.TextChunk;
import com.ragchat.service.ChunkingService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implementation of ChunkingService.
 *
 * <p>Splits text into overlapping chunks while respecting word boundaries. Uses configuration from
 * RagConfig for default chunk size and overlap.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChunkingServiceImpl implements ChunkingService {

  private final RagConfig ragConfig;

  private static final int TOKEN_TO_CHAR_RATIO = 4; // 1 token ≈ 4 characters

  @Override
  public List<TextChunk> chunkText(String text) {
    return chunkText(
        text, ragConfig.getChunking().getChunkSize(), ragConfig.getChunking().getChunkOverlap());
  }

  @Override
  public List<TextChunk> chunkText(String text, int chunkSize, int overlap) {
    if (text == null || text.trim().isEmpty()) {
      log.warn("Attempted to chunk null or empty text");
      return new ArrayList<>();
    }

    if (chunkSize <= 0) {
      throw new IllegalArgumentException("Chunk size must be positive");
    }

    if (overlap < 0 || overlap >= chunkSize) {
      throw new IllegalArgumentException("Overlap must be non-negative and less than chunk size");
    }

    List<TextChunk> chunks = new ArrayList<>();
    String cleanText = text.trim();
    int textLength = cleanText.length();
    int minChunkSize = ragConfig.getChunking().getMinChunkSize();

    // For very short text, create a single chunk regardless of min size
    if (textLength <= chunkSize) {
      if (!cleanText.isEmpty()) {
        TextChunk chunk =
            TextChunk.builder()
                .text(cleanText)
                .index(0)
                .startChar(0)
                .endChar(textLength)
                .tokenCount(estimateTokenCount(cleanText))
                .build();
        chunks.add(chunk);
        log.debug(
            "Created single chunk for short text ({} chars < chunk size {})",
            textLength,
            chunkSize);
      }
      return chunks;
    }

    int currentStart = 0;
    int chunkIndex = 0;

    while (currentStart < textLength) {
      int currentEnd = Math.min(currentStart + chunkSize, textLength);

      // Adjust end to word boundary (don't split words)
      if (currentEnd < textLength) {
        currentEnd = findWordBoundary(cleanText, currentEnd);
      }

      // Extract chunk text
      String chunkText = cleanText.substring(currentStart, currentEnd).trim();

      // Only create chunk if it meets minimum size
      if (chunkText.length() >= minChunkSize) {
        TextChunk chunk =
            TextChunk.builder()
                .text(chunkText)
                .index(chunkIndex)
                .startChar(currentStart)
                .endChar(currentEnd)
                .tokenCount(estimateTokenCount(chunkText))
                .build();

        chunks.add(chunk);
        chunkIndex++;
      }

      // Move to next chunk with overlap
      currentStart = currentEnd - overlap;

      // Prevent infinite loop if chunk is too small
      if (currentStart >= textLength - minChunkSize) {
        break;
      }
    }

    log.debug(
        "Chunked text into {} chunks (total: {} chars, chunk size: {}, overlap: {})",
        chunks.size(),
        textLength,
        chunkSize,
        overlap);

    return chunks;
  }

  @Override
  public int estimateTokenCount(String text) {
    if (text == null || text.isEmpty()) {
      return 0;
    }
    // Simple heuristic: 1 token ≈ 4 characters for English text
    return Math.max(1, text.length() / TOKEN_TO_CHAR_RATIO);
  }

  /**
   * Find the nearest word boundary before the specified position.
   *
   * <p>Looks backwards for space, newline, or punctuation to avoid splitting words.
   *
   * @param text the text to search.
   * @param position the target position.
   * @return adjusted position at word boundary.
   */
  private int findWordBoundary(String text, int position) {
    if (position >= text.length()) {
      return text.length();
    }

    // Look back up to 50 characters for a word boundary
    int lookback = Math.min(50, position);

    for (int i = 0; i < lookback; i++) {
      char c = text.charAt(position - i - 1);
      if (Character.isWhitespace(c) || c == '.' || c == '!' || c == '?' || c == ',' || c == ';') {
        return position - i;
      }
    }

    // If no boundary found, use original position
    return position;
  }
}
