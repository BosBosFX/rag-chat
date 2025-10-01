package com.ragchat.service.impl;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.entity.ChatMessage;
import com.ragchat.entity.ChatSession;
import com.ragchat.exception.ContextSizeExceededException;
import com.ragchat.exception.ResourceNotFoundException;
import com.ragchat.mapper.ChatMessageMapper;
import com.ragchat.repository.ChatMessageRepository;
import com.ragchat.repository.ChatSessionRepository;
import com.ragchat.service.ChatMessageService;
import com.ragchat.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of ChatMessageService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ChatMessageServiceImpl implements ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageMapper messageMapper;

    @Override
    public MessageDTO createMessage(UUID sessionId, String userId, CreateMessageRequest request) {
        log.debug("Creating message in session: {} for user: {}", sessionId, userId);

        // Verify session exists and belongs to user
        ChatSession session = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        // Validate context size if present
        if (request.getRetrievedContext() != null && !request.getRetrievedContext().isEmpty()) {
            long contextSize = JsonUtils.calculateJsonSize(request.getRetrievedContext());
            if (contextSize > JsonUtils.getMaxContextSize()) {
                throw new ContextSizeExceededException(contextSize, JsonUtils.getMaxContextSize());
            }
            log.debug("Retrieved context size: {} bytes", contextSize);
        }

        // Create message
        ChatMessage message = messageMapper.toEntity(request);
        message.setSession(session);

        ChatMessage savedMessage = messageRepository.save(message);

        log.info("Created message: {} in session: {}", savedMessage.getId(), sessionId);
        return messageMapper.toDTO(savedMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MessageDTO> getMessageHistory(UUID sessionId, String userId, Pageable pageable) {
        log.debug("Fetching message history for session: {} and user: {}", sessionId, userId);

        // Verify session exists and belongs to user
        sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        // Fetch messages with user validation in query
        Page<ChatMessage> messages = messageRepository.findBySessionIdAndUserId(
                sessionId, userId, pageable);

        return messages.map(messageMapper::toDTO);
    }
}
