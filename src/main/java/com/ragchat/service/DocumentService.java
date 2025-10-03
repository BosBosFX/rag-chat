package com.ragchat.service;

import com.ragchat.dto.request.CreateDocumentRequest;
import com.ragchat.dto.response.DocumentChunkDTO;
import com.ragchat.dto.response.DocumentDTO;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service for managing documents in the knowledge base.
 *
 * <p>
 * Handles document upload, chunking, embedding, and storage. Orchestrates
 * ChunkingService and
 * EmbeddingService to process documents for RAG.
 */
public interface DocumentService {

    /**
     * Upload and process a document.
     *
     * <p>
     * Steps: 1. Save document 2. Chunk text 3. Generate embeddings 4. Store chunks
     * with embeddings
     *
     * @param request the document data.
     * @param userId  the user uploading the document.
     * @return the created document DTO.
     */
    DocumentDTO uploadDocument(CreateDocumentRequest request, String userId);

    /**
     * Get document by ID.
     *
     * @param documentId the document ID.
     * @param userId     the requesting user ID (for access control).
     * @return the document DTO.
     */
    DocumentDTO getDocument(UUID documentId, String userId);

    /**
     * List all documents with pagination.
     *
     * @param userId   the user ID (null for all documents, admin only).
     * @param pageable pagination parameters.
     * @return page of documents.
     */
    Page<DocumentDTO> listDocuments(String userId, Pageable pageable);

    /**
     * Search documents by text.
     *
     * @param query    search query.
     * @param userId   user ID for filtering (null for all).
     * @param pageable pagination parameters.
     * @return page of matching documents.
     */
    Page<DocumentDTO> searchDocuments(String query, String userId, Pageable pageable);

    /**
     * Delete a document and all its chunks.
     *
     * @param documentId the document ID.
     * @param userId     the requesting user ID (for access control).
     */
    void deleteDocument(UUID documentId, String userId);

    /**
     * Re-process document (re-chunk and re-embed).
     *
     * <p>
     * Useful after configuration changes or to fix processing issues.
     *
     * @param documentId the document ID.
     * @param userId     the requesting user ID.
     * @return the updated document DTO.
     */
    DocumentDTO reprocessDocument(UUID documentId, String userId);

    /**
     * Get chunks for a document.
     *
     * @param documentId the document ID.
     * @return list of chunk DTOs.
     */
    List<DocumentChunkDTO> getDocumentChunks(UUID documentId);

    /**
     * Count total active documents.
     *
     * @return number of active documents.
     */
    long countActiveDocuments();

    /**
     * Count active documents for a user.
     *
     * @param userId the user ID.
     * @return number of active documents for user.
     */
    long countUserDocuments(String userId);
}
