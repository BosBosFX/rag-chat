package com.ragchat.dto.response;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response DTO for document information. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentDTO {

    private UUID id;

    private String title;

    private String content;

    private String source;

    private String fileName;

    private String fileType;

    private Long fileSize;

    private Map<String, Object> metadata;

    private String userId;

    private Boolean isActive;

    private Integer chunkCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String createdBy;
}
