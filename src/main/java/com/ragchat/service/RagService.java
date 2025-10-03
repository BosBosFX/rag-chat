package com.ragchat.service;

import com.ragchat.dto.request.ChatRequest;
import com.ragchat.dto.response.ChatResponse;

/**
 * Service for RAG (Retrieval-Augmented Generation) operations.
 *
 * <p>
 * Orchestrates the complete RAG flow: query embedding, vector search, context
 * building, LLM
 * generation, and conversation storage.
 */
public interface RagService {

    /**
     * Process a chat query with RAG.
     *
     * <p>
     * Complete flow: 1. Get/create session 2. Store USER message 3. Embed query 4.
     * Vector search
     * 5. Build context 6. Generate response 7. Store ASSISTANT message 8. Return
     * response
     *
     * @param request the chat request.
     * @return the chat response with AI answer and sources.
     */
    ChatResponse processQuery(ChatRequest request);
}
