package com.ragchat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Metadata about the retrieval and generation process. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetrievalMetadata {

    private int chunksRetrieved;

    private double averageScore;

    private long retrievalTimeMs;

    private long generationTimeMs;

    private long totalTimeMs;
}
