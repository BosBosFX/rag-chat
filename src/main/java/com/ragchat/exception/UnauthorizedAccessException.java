package com.ragchat.exception;

import java.util.UUID;

/**
 * Exception thrown when a user attempts to access a resource they don't own
 */
public class UnauthorizedAccessException extends RuntimeException {

    private final String userId;
    private final String resourceType;
    private final String resourceId;

    public UnauthorizedAccessException(String userId, String resourceType, UUID resourceId) {
        super(String.format("User %s is not authorized to access %s with id: %s",
                userId, resourceType, resourceId));
        this.userId = userId;
        this.resourceType = resourceType;
        this.resourceId = resourceId.toString();
    }

    public UnauthorizedAccessException(String message) {
        super(message);
        this.userId = "unknown";
        this.resourceType = "Resource";
        this.resourceId = "unknown";
    }

    public String getUserId() {
        return userId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }
}
