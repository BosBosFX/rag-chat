package com.ragchat.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for setting favorite status of a session
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SetFavoriteRequest {

    @NotNull(message = "Favorite status is required")
    private Boolean isFavorite;
}
