package com.ragchat.service;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Service interface for chat message operations
 */
public interface ChatMessageService {

    /**
     * Create a new message in a session
     */
    MessageDTO createMessage(UUID sessionId, String userId, CreateMessageRequest request);

    /**
     * Get message history for a session
     */
    Page<MessageDTO> getMessageHistory(UUID sessionId, String userId, Pageable pageable);
}
