package com.ragchat.service.impl;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.request.RenameSessionRequest;
import com.ragchat.dto.request.SetFavoriteRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.entity.ChatSession;
import com.ragchat.exception.ResourceNotFoundException;
import com.ragchat.exception.UnauthorizedAccessException;
import com.ragchat.mapper.ChatSessionMapper;
import com.ragchat.repository.ChatSessionRepository;
import com.ragchat.service.ChatSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementation of ChatSessionService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ChatSessionServiceImpl implements ChatSessionService {

    private final ChatSessionRepository sessionRepository;
    private final ChatSessionMapper sessionMapper;

    @Override
    public SessionDTO createSession(CreateSessionRequest request) {
        log.debug("Creating new session for user: {}", request.getUserId());

        ChatSession session = sessionMapper.toEntity(request);
        ChatSession savedSession = sessionRepository.save(session);

        log.info("Created session with id: {} for user: {}", savedSession.getId(), request.getUserId());
        return sessionMapper.toDTO(savedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionDTO> getUserSessions(String userId, Boolean isFavorite, String searchTerm, Pageable pageable) {
        log.debug("Fetching sessions for user: {} with filters - favorite: {}, search: {}",
                userId, isFavorite, searchTerm);

        Page<ChatSession> sessions = sessionRepository.findByUserIdWithFilters(
                userId, isFavorite, searchTerm, pageable);

        return sessions.map(sessionMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDTO getSessionById(UUID sessionId, String userId) {
        log.debug("Fetching session: {} for user: {}", sessionId, userId);

        ChatSession session = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        return sessionMapper.toDTO(session);
    }

    @Override
    public SessionDTO renameSession(UUID sessionId, String userId, RenameSessionRequest request) {
        log.debug("Renaming session: {} for user: {}", sessionId, userId);

        ChatSession session = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        session.setSessionName(request.getSessionName());
        ChatSession updatedSession = sessionRepository.save(session);

        log.info("Renamed session: {} to: {}", sessionId, request.getSessionName());
        return sessionMapper.toDTO(updatedSession);
    }

    @Override
    public SessionDTO setFavorite(UUID sessionId, String userId, SetFavoriteRequest request) {
        log.debug("Setting favorite status for session: {} to: {}", sessionId, request.getIsFavorite());

        ChatSession session = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        session.setIsFavorite(request.getIsFavorite());
        ChatSession updatedSession = sessionRepository.save(session);

        log.info("Set favorite status for session: {} to: {}", sessionId, request.getIsFavorite());
        return sessionMapper.toDTO(updatedSession);
    }

    @Override
    public void softDeleteSession(UUID sessionId, String userId) {
        log.debug("Soft deleting session: {} for user: {}", sessionId, userId);

        int updated = sessionRepository.softDeleteSession(sessionId, userId, LocalDateTime.now());

        if (updated == 0) {
            // Session not found or already deleted
            throw new ResourceNotFoundException("Session", sessionId);
        }

        log.info("Soft deleted session: {}", sessionId);
    }

    @Override
    public void hardDeleteSession(UUID sessionId, String userId) {
        log.debug("Hard deleting session: {} for user: {}", sessionId, userId);

        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", sessionId));

        // Verify user owns the session
        if (!session.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException(userId, "Session", sessionId);
        }

        sessionRepository.delete(session);
        log.info("Hard deleted session: {}", sessionId);
    }
}
