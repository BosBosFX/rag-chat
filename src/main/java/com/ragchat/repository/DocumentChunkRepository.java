package com.ragchat.repository;

import com.ragchat.entity.DocumentChunk;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for DocumentChunk entity.
 *
 * <p>
 * Provides data access operations for document chunks including vector
 * similarity search using
 * pgvector extension.
 */
@Repository
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {

    /** Find all chunks for a document (ordered by chunk index). */
    List<DocumentChunk> findByDocumentIdOrderByChunkIndexAsc(UUID documentId);

    /** Delete all chunks for a document. */
    @Modifying
    void deleteByDocumentId(UUID documentId);

    /** Count chunks for a document. */
    @Query(value = "SELECT COUNT(*) FROM document_chunks WHERE document_id = :documentId", nativeQuery = true)
    long countByDocumentId(@Param("documentId") UUID documentId);

    /**
     * Find similar chunks using vector cosine similarity search.
     *
     * <p>
     * Uses pgvector's cosine similarity operator (<=>). Returns chunks with
     * similarity score above
     * the threshold, ordered by similarity (highest first).
     *
     * @param queryEmbedding the query embedding as a string (e.g., "[0.1, 0.2,
     *                       ...]").
     * @param threshold      minimum similarity score (0.0 to 1.0).
     * @param limit          maximum number of results.
     * @return list of object arrays containing [chunk_id, document_id, chunk_text,
     *         similarity_score,
     *         chunk_index].
     */
    @Query(value = "SELECT "
            + "dc.id, "
            + "dc.document_id, "
            + "dc.chunk_text, "
            + "dc.chunk_index, "
            + "dc.token_count, "
            + "1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) AS similarity "
            + "FROM document_chunks dc "
            + "INNER JOIN documents d ON dc.document_id = d.id "
            + "WHERE d.is_active = true "
            + "AND dc.embedding IS NOT NULL "
            + "AND 1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) >= :threshold "
            + "ORDER BY similarity DESC "
            + "LIMIT :limit", nativeQuery = true)
    List<Object[]> findSimilarChunks(
            @Param("queryEmbedding") String queryEmbedding,
            @Param("threshold") double threshold,
            @Param("limit") int limit);

    /**
     * Find top K most similar chunks (without threshold).
     *
     * <p>
     * Returns the top K chunks regardless of similarity score.
     *
     * @param queryEmbedding the query embedding as a string.
     * @param topK           number of results to return.
     * @return list of object arrays containing chunk data and similarity scores.
     */
    @Query(value = "SELECT "
            + "dc.id, "
            + "dc.document_id, "
            + "dc.chunk_text, "
            + "dc.chunk_index, "
            + "dc.token_count, "
            + "1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) AS similarity "
            + "FROM document_chunks dc "
            + "INNER JOIN documents d ON dc.document_id = d.id "
            + "WHERE d.is_active = true "
            + "AND dc.embedding IS NOT NULL "
            + "ORDER BY similarity DESC "
            + "LIMIT :topK", nativeQuery = true)
    List<Object[]> findTopKSimilarChunks(
            @Param("queryEmbedding") String queryEmbedding, @Param("topK") int topK);

    /**
     * Find similar chunks filtered by document IDs.
     *
     * <p>
     * Searches for similar chunks only within specific documents.
     *
     * @param queryEmbedding the query embedding.
     * @param documentIds    list of document IDs to search within.
     * @param threshold      minimum similarity score.
     * @param limit          maximum number of results.
     * @return list of similar chunks.
     */
    @Query(value = "SELECT "
            + "dc.id, "
            + "dc.document_id, "
            + "dc.chunk_text, "
            + "dc.chunk_index, "
            + "dc.token_count, "
            + "1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) AS similarity "
            + "FROM document_chunks dc "
            + "INNER JOIN documents d ON dc.document_id = d.id "
            + "WHERE d.is_active = true "
            + "AND dc.document_id IN :documentIds "
            + "AND dc.embedding IS NOT NULL "
            + "AND 1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) >= :threshold "
            + "ORDER BY similarity DESC "
            + "LIMIT :limit", nativeQuery = true)
    List<Object[]> findSimilarChunksInDocuments(
            @Param("queryEmbedding") String queryEmbedding,
            @Param("documentIds") List<UUID> documentIds,
            @Param("threshold") double threshold,
            @Param("limit") int limit);

    /**
     * Get average similarity score for a query.
     *
     * <p>
     * Useful for understanding query quality and relevance.
     *
     * @param queryEmbedding the query embedding.
     * @param limit          number of top chunks to average.
     * @return average similarity score.
     */
    @Query(value = "SELECT AVG(similarity) FROM ("
            + "SELECT 1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)) AS similarity "
            + "FROM document_chunks dc "
            + "INNER JOIN documents d ON dc.document_id = d.id "
            + "WHERE d.is_active = true AND dc.embedding IS NOT NULL "
            + "ORDER BY dc.embedding <=> CAST(:queryEmbedding AS vector) "
            + "LIMIT :limit) AS top_chunks", nativeQuery = true)
    Double getAverageSimilarityScore(
            @Param("queryEmbedding") String queryEmbedding, @Param("limit") int limit);

    /** Count chunks with embeddings. */
    @Query(value = "SELECT COUNT(*) FROM document_chunks WHERE embedding IS NOT NULL", nativeQuery = true)
    long countChunksWithEmbeddings();

    /** Count chunks without embeddings (need processing). */
    @Query(value = "SELECT COUNT(*) FROM document_chunks WHERE embedding IS NULL", nativeQuery = true)
    long countChunksWithoutEmbeddings();
}
