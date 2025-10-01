package com.ragchat.repository;

import com.ragchat.entity.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for ChatSession entity
 */
@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, UUID> {

        /**
         * Find all active (non-deleted) sessions for a user
         */
        Page<ChatSession> findByUserIdAndDeletedAtIsNull(String userId, Pageable pageable);

        /**
         * Find active session by id and user id
         */
        Optional<ChatSession> findByIdAndUserIdAndDeletedAtIsNull(UUID id, String userId);

        /**
         * Find active sessions by user id and session name (case-insensitive search)
         */
        Page<ChatSession> findByUserIdAndSessionNameContainingIgnoreCaseAndDeletedAtIsNull(
                        String userId, String searchTerm, Pageable pageable);

        /**
         * Find active favorite sessions for a user
         */
        Page<ChatSession> findByUserIdAndIsFavoriteAndDeletedAtIsNull(
                        String userId, Boolean isFavorite, Pageable pageable);

        /**
         * Find active sessions with filtering and search
         */
        @Query("SELECT s FROM ChatSession s WHERE s.userId = :userId " +
                        "AND s.deletedAt IS NULL " +
                        "AND (:isFavorite IS NULL OR s.isFavorite = :isFavorite) " +
                        "AND (COALESCE(:searchTerm, '') = '' OR LOWER(s.sessionName) LIKE CONCAT('%', LOWER(COALESCE(:searchTerm, '')), '%'))")
        Page<ChatSession> findByUserIdWithFilters(
                        @Param("userId") String userId,
                        @Param("isFavorite") Boolean isFavorite,
                        @Param("searchTerm") String searchTerm,
                        Pageable pageable);

        /**
         * Count messages in a session
         */
        @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.session.id = :sessionId")
        Long countMessagesBySessionId(@Param("sessionId") UUID sessionId);

        /**
         * Soft delete a session by setting deletedAt timestamp
         */
        @Modifying
        @Query("UPDATE ChatSession s SET s.deletedAt = :deletedAt, s.updatedAt = :deletedAt " +
                        "WHERE s.id = :sessionId AND s.userId = :userId AND s.deletedAt IS NULL")
        int softDeleteSession(
                        @Param("sessionId") UUID sessionId,
                        @Param("userId") String userId,
                        @Param("deletedAt") LocalDateTime deletedAt);

        /**
         * Check if session exists and belongs to user
         */
        boolean existsByIdAndUserIdAndDeletedAtIsNull(UUID id, String userId);
}
