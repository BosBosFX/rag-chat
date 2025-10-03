package com.ragchat.service.impl;

import com.ragchat.config.RagConfig;
import com.ragchat.dto.request.ChatRequest;
import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.response.ChatResponse;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.dto.response.RetrievalMetadata;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.dto.response.SourceReference;
import com.ragchat.entity.Document;
import com.ragchat.entity.MessageSender;
import com.ragchat.repository.DocumentChunkRepository;
import com.ragchat.repository.DocumentRepository;
import com.ragchat.service.ChatMessageService;
import com.ragchat.service.ChatSessionService;
import com.ragchat.service.EmbeddingService;
import com.ragchat.service.HuggingFaceService;
import com.ragchat.service.RagService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of RagService.
 *
 * <p>
 * Orchestrates the complete RAG pipeline from query to response.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RagServiceImpl implements RagService {

    private final ChatSessionService sessionService;
    private final ChatMessageService messageService;
    private final EmbeddingService embeddingService;
    private final HuggingFaceService huggingFaceService;
    private final DocumentChunkRepository chunkRepository;
    private final DocumentRepository documentRepository;
    private final RagConfig ragConfig;

    @Override
    @Transactional
    public ChatResponse processQuery(ChatRequest request) {
        long startTime = System.currentTimeMillis();

        log.info(
                "Processing RAG query for user: {}, message: {}",
                request.getUserId(),
                request.getMessage());

        // Step 1: Get or create session
        UUID sessionId = getOrCreateSession(request);
        log.debug("Using session: {}", sessionId);

        // Step 2: Store USER message
        long userMessageStart = System.currentTimeMillis();
        MessageDTO userMessage = storeUserMessage(sessionId, request.getUserId(), request.getMessage());
        log.debug("Stored USER message: {}", userMessage.getId());

        // Step 3: Embed user query
        long retrievalStart = System.currentTimeMillis();
        float[] queryEmbedding = embeddingService.embed(request.getMessage());
        log.debug("Generated query embedding ({}D)", queryEmbedding.length);

        // Step 4: Vector search for similar chunks
        List<Object[]> similarChunks = chunkRepository.findTopKSimilarChunks(
                embeddingToString(queryEmbedding), ragConfig.getRetrieval().getTopKResults());

        log.debug("Retrieved {} similar chunks", similarChunks.size());

        // Step 5: Build context and sources
        List<SourceReference> sources = new ArrayList<>();
        StringBuilder contextBuilder = new StringBuilder();
        double totalScore = 0.0;

        for (Object[] chunk : similarChunks) {
            UUID chunkId = (UUID) chunk[0];
            UUID documentId = (UUID) chunk[1];
            String chunkText = (String) chunk[2];
            Integer chunkIndex = (Integer) chunk[3];
            Double similarity = chunk.length > 5 ? ((Number) chunk[5]).doubleValue() : 0.0;

            // Get document title
            Optional<Document> doc = documentRepository.findById(documentId);
            String docTitle = doc.map(Document::getTitle).orElse("Unknown");

            // Add to sources
            sources.add(
                    SourceReference.builder()
                            .documentId(documentId)
                            .title(docTitle)
                            .snippet(chunkText.substring(0, Math.min(200, chunkText.length())))
                            .relevanceScore(similarity)
                            .chunkIndex(chunkIndex)
                            .build());

            // Add to context
            contextBuilder.append(chunkText).append("\n\n");
            totalScore += similarity;

            // Check context length limit
            if (contextBuilder.length() >= ragConfig.getRetrieval().getMaxContextLength()) {
                break;
            }
        }

        String context = contextBuilder.toString().trim();
        double averageScore = similarChunks.isEmpty() ? 0.0 : totalScore / similarChunks.size();
        long retrievalTime = System.currentTimeMillis() - retrievalStart;

        log.debug(
                "Built context: {} chars, avg score: {:.2f}, time: {}ms",
                context.length(),
                averageScore,
                retrievalTime);

        // Step 6: Build prompt and generate response
        long generationStart = System.currentTimeMillis();
        String prompt = buildPrompt(context, request.getMessage());
        String aiResponse = huggingFaceService.generateResponse(prompt);
        long generationTime = System.currentTimeMillis() - generationStart;

        log.debug("Generated response: {} chars, time: {}ms", aiResponse.length(), generationTime);

        // Step 7: Store ASSISTANT message with retrieved context
        Map<String, Object> retrievedContext = buildRetrievedContext(sources, averageScore);
        MessageDTO assistantMessage = storeAssistantMessage(sessionId, request.getUserId(), aiResponse,
                retrievedContext);

        log.debug("Stored ASSISTANT message: {}", assistantMessage.getId());

        // Step 8: Build response
        long totalTime = System.currentTimeMillis() - startTime;

        RetrievalMetadata metadata = RetrievalMetadata.builder()
                .chunksRetrieved(similarChunks.size())
                .averageScore(averageScore)
                .retrievalTimeMs(retrievalTime)
                .generationTimeMs(generationTime)
                .totalTimeMs(totalTime)
                .build();

        ChatResponse response = ChatResponse.builder()
                .sessionId(sessionId)
                .messageId(assistantMessage.getId())
                .response(aiResponse)
                .sources(ragConfig.getGeneration().isIncludeSources() ? sources : List.of())
                .retrievalMetadata(metadata)
                .build();

        log.info(
                "RAG query processed successfully: session={}, chunks={}, score={:.2f}, time={}ms",
                sessionId,
                similarChunks.size(),
                averageScore,
                totalTime);

        return response;
    }

    /**
     * Get existing session or create a new one.
     *
     * @param request the chat request.
     * @return session ID.
     */
    private UUID getOrCreateSession(ChatRequest request) {
        if (request.getSessionId() != null) {
            // Try to get existing session
            try {
                SessionDTO session = sessionService.getSessionById(request.getSessionId(), request.getUserId());
                return session.getId();
            } catch (Exception e) {
                log.warn(
                        "Session {} not found for user {}, creating new session",
                        request.getSessionId(),
                        request.getUserId());
            }
        }

        // Create new session
        String sessionName = request.getSessionName() != null
                ? request.getSessionName()
                : "Chat - " + new Date().toString();

        CreateSessionRequest sessionRequest = CreateSessionRequest.builder().userId(request.getUserId())
                .sessionName(sessionName).build();

        SessionDTO newSession = sessionService.createSession(sessionRequest);
        log.debug("Created new session: {}", newSession.getId());
        return newSession.getId();
    }

    /**
     * Store USER message.
     *
     * @param sessionId the session ID.
     * @param userId    the user ID.
     * @param message   the message text.
     * @return the saved message DTO.
     */
    private MessageDTO storeUserMessage(UUID sessionId, String userId, String message) {
        CreateMessageRequest messageRequest = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content(message)
                .retrievedContext(null)
                .build();

        return messageService.createMessage(sessionId, userId, messageRequest);
    }

    /**
     * Store ASSISTANT message with retrieved context.
     *
     * @param sessionId        the session ID.
     * @param userId           the user ID.
     * @param response         the AI response text.
     * @param retrievedContext the context metadata.
     * @return the saved message DTO.
     */
    private MessageDTO storeAssistantMessage(
            UUID sessionId, String userId, String response, Map<String, Object> retrievedContext) {
        CreateMessageRequest messageRequest = CreateMessageRequest.builder()
                .sender(MessageSender.ASSISTANT)
                .content(response)
                .retrievedContext(retrievedContext)
                .build();

        return messageService.createMessage(sessionId, userId, messageRequest);
    }

    /**
     * Build prompt for LLM with context and question.
     *
     * @param context  the retrieved context.
     * @param question the user question.
     * @return formatted prompt.
     */
    private String buildPrompt(String context, String question) {
        if (context == null || context.isEmpty()) {
            return String.format(
                    "You are a helpful AI assistant. Answer the following question:\n\nQuestion: %s\n\nAnswer:",
                    question);
        }

        return String.format(
                "You are a helpful AI assistant. Answer the user's question based on the following context"
                        + " from the knowledge base. If the context doesn't contain relevant information, say so"
                        + " clearly.\n\n"
                        + "Context from knowledge base:\n%s\n\n"
                        + "User Question: %s\n\n"
                        + "Answer based on the context above:",
                context, question);
    }

    /**
     * Build retrieved context metadata for storage.
     *
     * @param sources      the source references.
     * @param averageScore the average similarity score.
     * @return context metadata map.
     */
    private Map<String, Object> buildRetrievedContext(
            List<SourceReference> sources, double averageScore) {
        Map<String, Object> context = new HashMap<>();
        context.put("source", "vector_db");
        context.put("chunks_retrieved", sources.size());
        context.put("average_score", averageScore);
        context.put("sources", sources);
        context.put("timestamp", new Date().toString());
        return context;
    }

    /**
     * Convert float array embedding to pgvector string format.
     *
     * @param embedding the embedding array.
     * @return string representation "[0.1, 0.2, ...]".
     */
    private String embeddingToString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0)
                sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
