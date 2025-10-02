package com.ragchat.repository;

import com.ragchat.entity.Document;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Document entity.
 *
 * <p>
 * Provides data access operations for knowledge base documents including
 * search, filtering, and
 * pagination.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    /** Find all active documents with pagination. */
    Page<Document> findByIsActive(Boolean isActive, Pageable pageable);

    /** Find active documents by user ID. */
    Page<Document> findByUserIdAndIsActive(String userId, Boolean isActive, Pageable pageable);

    /** Find active document by ID. */
    Optional<Document> findByIdAndIsActive(UUID id, Boolean isActive);

    /** Find active document by ID and user ID. */
    Optional<Document> findByIdAndUserIdAndIsActive(UUID id, String userId, Boolean isActive);

    /** Find all active documents for a user (ordered by creation date). */
    List<Document> findByUserIdAndIsActiveOrderByCreatedAtDesc(String userId, Boolean isActive);

    /** Search documents by title or content (case-insensitive). */
    @Query("SELECT d FROM Document d WHERE d.isActive = true AND "
            + "(LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%')) OR "
            + "LOWER(d.content) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Document> searchDocuments(@Param("search") String search, Pageable pageable);

    /** Search active documents by user with filters. */
    @Query("SELECT d FROM Document d WHERE d.isActive = true "
            + "AND (:userId IS NULL OR d.userId = :userId) "
            + "AND (:source IS NULL OR d.source = :source) "
            + "AND (COALESCE(:search, '') = '' OR "
            + "LOWER(d.title) LIKE CONCAT('%', LOWER(COALESCE(:search, '')), '%') OR "
            + "LOWER(d.content) LIKE CONCAT('%', LOWER(COALESCE(:search, '')), '%'))")
    Page<Document> findByUserIdWithFilters(
            @Param("userId") String userId,
            @Param("source") String source,
            @Param("search") String search,
            Pageable pageable);

    /** Count active documents. */
    @Query("SELECT COUNT(d) FROM Document d WHERE d.isActive = true")
    long countActiveDocuments();

    /** Count active documents by user. */
    long countByUserIdAndIsActive(String userId, Boolean isActive);

    /** Count active documents by source. */
    long countBySourceAndIsActive(String source, Boolean isActive);

    /** Check if document exists and is active. */
    boolean existsByIdAndIsActive(UUID id, Boolean isActive);

    /** Find documents by source. */
    List<Document> findBySourceAndIsActive(String source, Boolean isActive);
}
