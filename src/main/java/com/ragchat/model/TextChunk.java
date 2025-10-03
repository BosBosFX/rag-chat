package com.ragchat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model class representing a chunk of text.
 *
 * <p>
 * Used during document processing to represent text segments before they are
 * persisted as
 * DocumentChunk entities.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TextChunk {

    /** The text content of the chunk. */
    private String text;

    /** The index of this chunk in the document (0-based). */
    private int index;

    /** Starting character position in the original document. */
    private int startChar;

    /** Ending character position in the original document. */
    private int endChar;

    /** Estimated token count for this chunk. */
    private int tokenCount;

    /**
     * Get the length of the chunk in characters.
     *
     * @return number of characters in the chunk.
     */
    public int getLength() {
        return text != null ? text.length() : 0;
    }

    /**
     * Check if this chunk is empty.
     *
     * @return true if chunk has no text, false otherwise.
     */
    public boolean isEmpty() {
        return text == null || text.trim().isEmpty();
    }
}
