package com.ragchat.dto.response;

import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response DTO for RAG-enabled chat. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatResponse {

    private UUID sessionId;

    private UUID messageId;

    private String response;

    private List<SourceReference> sources;

    private RetrievalMetadata retrievalMetadata;
}
