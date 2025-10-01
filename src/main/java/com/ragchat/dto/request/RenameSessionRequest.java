package com.ragchat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for renaming a chat session
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RenameSessionRequest {

    @NotBlank(message = "Session name is required")
    @Size(max = 500, message = "Session name must not exceed 500 characters")
    private String sessionName;
}
