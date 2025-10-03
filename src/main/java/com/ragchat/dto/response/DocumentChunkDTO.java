package com.ragchat.dto.response;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response DTO for document chunk information. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentChunkDTO {

    private UUID id;

    private UUID documentId;

    private String chunkText;

    private Integer chunkIndex;

    private Integer startChar;

    private Integer endChar;

    private Integer tokenCount;

    private Boolean hasEmbedding;

    private Map<String, Object> metadata;

    private LocalDateTime createdAt;
}
