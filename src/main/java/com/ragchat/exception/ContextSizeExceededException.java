package com.ragchat.exception;

/**
 * Exception thrown when retrieved context size exceeds the maximum allowed size
 */
public class ContextSizeExceededException extends RuntimeException {

    private final long actualSize;
    private final long maxSize;

    public ContextSizeExceededException(long actualSize, long maxSize) {
        super(String.format("Context size (%d bytes) exceeds maximum allowed size (%d bytes)",
                actualSize, maxSize));
        this.actualSize = actualSize;
        this.maxSize = maxSize;
    }

    public long getActualSize() {
        return actualSize;
    }

    public long getMaxSize() {
        return maxSize;
    }
}
