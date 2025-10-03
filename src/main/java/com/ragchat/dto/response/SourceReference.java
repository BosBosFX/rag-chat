package com.ragchat.dto.response;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO representing a source reference in RAG response. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SourceReference {

    private UUID documentId;

    private String title;

    private String snippet;

    private double relevanceScore;

    private int chunkIndex;
}
