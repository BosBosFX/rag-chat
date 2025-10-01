package com.ragchat.repository;

import com.ragchat.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for ChatMessage entity
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    /**
     * Find messages by session id, ordered by creation time ascending (oldest
     * first)
     */
    Page<ChatMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId, Pageable pageable);

    /**
     * Find messages by session id, ordered by creation time descending (newest
     * first)
     */
    Page<ChatMessage> findBySessionIdOrderByCreatedAtDesc(UUID sessionId, Pageable pageable);

    /**
     * Count messages in a session
     */
    Long countBySessionId(UUID sessionId);

    /**
     * Find messages by session id with custom query to ensure session is active
     */
    @Query("SELECT m FROM ChatMessage m " +
            "JOIN m.session s " +
            "WHERE s.id = :sessionId AND s.userId = :userId AND s.deletedAt IS NULL " +
            "ORDER BY m.createdAt ASC")
    Page<ChatMessage> findBySessionIdAndUserId(
            @Param("sessionId") UUID sessionId,
            @Param("userId") String userId,
            Pageable pageable);

    /**
     * Delete all messages for a session (used for hard delete)
     */
    void deleteBySessionId(UUID sessionId);
}
