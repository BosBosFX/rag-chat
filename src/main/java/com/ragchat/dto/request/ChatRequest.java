package com.ragchat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request DTO for RAG-enabled chat. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    /** Optional: session ID for continuing existing conversation. */
    private UUID sessionId;

    @NotBlank(message = "Message is required")
    @Size(max = 5000, message = "Message must not exceed 5000 characters")
    private String message;

    /** Optional: session name for new sessions. */
    @Size(max = 255, message = "Session name must not exceed 255 characters")
    private String sessionName;
}
