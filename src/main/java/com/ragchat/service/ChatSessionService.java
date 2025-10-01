package com.ragchat.service;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.request.RenameSessionRequest;
import com.ragchat.dto.request.SetFavoriteRequest;
import com.ragchat.dto.response.SessionDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Service interface for chat session operations
 */
public interface ChatSessionService {

    /**
     * Create a new chat session
     */
    SessionDTO createSession(CreateSessionRequest request);

    /**
     * Get all sessions for a user with optional filters
     */
    Page<SessionDTO> getUserSessions(String userId, Boolean isFavorite, String searchTerm, Pageable pageable);

    /**
     * Get a specific session by ID
     */
    SessionDTO getSessionById(UUID sessionId, String userId);

    /**
     * Rename a session
     */
    SessionDTO renameSession(UUID sessionId, String userId, RenameSessionRequest request);

    /**
     * Set favorite status of a session
     */
    SessionDTO setFavorite(UUID sessionId, String userId, SetFavoriteRequest request);

    /**
     * Soft delete a session
     */
    void softDeleteSession(UUID sessionId, String userId);

    /**
     * Hard delete a session (permanent)
     */
    void hardDeleteSession(UUID sessionId, String userId);
}
