package com.ragchat.dto.request;

import com.ragchat.entity.MessageSender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request DTO for creating a new message in a session
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMessageRequest {

    @NotNull(message = "Sender is required")
    private MessageSender sender;

    @NotBlank(message = "Content is required")
    @Size(max = 50000, message = "Message content must not exceed 50,000 characters")
    private String content;

    private Map<String, Object> retrievedContext;
}
