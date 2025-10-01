package com.ragchat.dto.response;

import com.ragchat.entity.MessageSender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for chat message
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageDTO {

    private UUID id;
    private UUID sessionId;
    private MessageSender sender;
    private String content;
    private Map<String, Object> retrievedContext;
    private LocalDateTime createdAt;
}
