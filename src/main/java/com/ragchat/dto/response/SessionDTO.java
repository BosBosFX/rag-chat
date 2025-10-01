package com.ragchat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for chat session
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDTO {

    private UUID id;
    private String userId;
    private String sessionName;
    private Boolean isFavorite;
    private Long messageCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
