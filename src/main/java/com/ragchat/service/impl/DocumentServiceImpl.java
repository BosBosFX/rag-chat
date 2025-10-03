package com.ragchat.service.impl;

import com.ragchat.dto.request.CreateDocumentRequest;
import com.ragchat.dto.response.DocumentChunkDTO;
import com.ragchat.dto.response.DocumentDTO;
import com.ragchat.entity.Document;
import com.ragchat.entity.DocumentChunk;
import com.ragchat.exception.ResourceNotFoundException;
import com.ragchat.exception.UnauthorizedAccessException;
import com.ragchat.mapper.DocumentChunkMapper;
import com.ragchat.mapper.DocumentMapper;
import com.ragchat.model.TextChunk;
import com.ragchat.repository.DocumentChunkRepository;
import com.ragchat.repository.DocumentRepository;
import com.ragchat.service.ChunkingService;
import com.ragchat.service.DocumentService;
import com.ragchat.service.EmbeddingService;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of DocumentService.
 *
 * <p>
 * Orchestrates document processing: chunking, embedding, and storage for RAG
 * system.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final DocumentMapper documentMapper;
    private final DocumentChunkMapper chunkMapper;

    @Override
    @Transactional
    public DocumentDTO uploadDocument(CreateDocumentRequest request, String userId) {
        log.info("Uploading document: {} for user: {}", request.getTitle(), userId);

        // Create and save document
        Document document = documentMapper.toEntity(request);
        document.setUserId(userId);
        document.setCreatedBy(userId);
        document.setFileSize(request.getContent() != null ? (long) request.getContent().length() : 0L);
        document = documentRepository.save(document);

        log.debug("Document saved with ID: {}", document.getId());

        // Process document: chunk and embed
        processDocumentChunks(document);

        // Refresh to get chunk count
        document = documentRepository.findById(document.getId()).orElseThrow();

        log.info(
                "Document uploaded successfully: {} ({} chunks)",
                document.getId(),
                document.getChunkCount());

        return documentMapper.toDto(document);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDTO getDocument(UUID documentId, String userId) {
        Document document = findDocumentByIdAndUser(documentId, userId);
        return documentMapper.toDto(document);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> listDocuments(String userId, Pageable pageable) {
        Page<Document> documents;

        if (userId != null) {
            documents = documentRepository.findByUserIdAndIsActive(userId, true, pageable);
        } else {
            // Admin: list all documents
            documents = documentRepository.findByIsActive(true, pageable);
        }

        return documents.map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> searchDocuments(String query, String userId, Pageable pageable) {
        if (userId != null) {
            return documentRepository
                    .findByUserIdWithFilters(userId, null, query, pageable)
                    .map(documentMapper::toDto);
        } else {
            return documentRepository.searchDocuments(query, pageable).map(documentMapper::toDto);
        }
    }

    @Override
    @Transactional
    public void deleteDocument(UUID documentId, String userId) {
        Document document = findDocumentByIdAndUser(documentId, userId);

        log.info("Deleting document: {} (user: {})", documentId, userId);

        // Soft delete
        document.softDelete();
        documentRepository.save(document);

        log.info("Document soft deleted: {}", documentId);
    }

    @Override
    @Transactional
    public DocumentDTO reprocessDocument(UUID documentId, String userId) {
        Document document = findDocumentByIdAndUser(documentId, userId);

        log.info("Reprocessing document: {} (user: {})", documentId, userId);

        // Delete existing chunks
        chunkRepository.deleteByDocumentId(documentId);
        chunkRepository.flush();

        // Re-process
        processDocumentChunks(document);

        // Refresh
        document = documentRepository.findById(documentId).orElseThrow();

        log.info("Document reprocessed: {} ({} chunks)", documentId, document.getChunkCount());

        return documentMapper.toDto(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentChunkDTO> getDocumentChunks(UUID documentId) {
        List<DocumentChunk> chunks = chunkRepository.findByDocumentIdOrderByChunkIndexAsc(documentId);
        return chunks.stream().map(chunkMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveDocuments() {
        return documentRepository.countActiveDocuments();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUserDocuments(String userId) {
        return documentRepository.countByUserIdAndIsActive(userId, true);
    }

    /**
     * Process document chunks: chunk text, generate embeddings, and store.
     *
     * @param document the document to process.
     */
    private void processDocumentChunks(Document document) {
        // Step 1: Chunk the text
        log.debug("Chunking document: {}", document.getId());
        List<TextChunk> textChunks = chunkingService.chunkText(document.getContent());

        if (textChunks.isEmpty()) {
            log.warn("No chunks created for document: {}", document.getId());
            return;
        }

        log.debug("Created {} chunks for document: {}", textChunks.size(), document.getId());

        // Step 2: Generate embeddings for all chunks
        log.debug("Generating embeddings for {} chunks", textChunks.size());
        List<String> chunkTexts = textChunks.stream().map(TextChunk::getText).collect(Collectors.toList());
        List<float[]> embeddings = embeddingService.embedBatch(chunkTexts);

        log.debug("Generated {} embeddings", embeddings.size());

        // Step 3: Create and save DocumentChunk entities
        for (int i = 0; i < textChunks.size(); i++) {
            TextChunk textChunk = textChunks.get(i);
            float[] embedding = i < embeddings.size() ? embeddings.get(i) : null;

            DocumentChunk chunk = DocumentChunk.builder()
                    .document(document)
                    .chunkText(textChunk.getText())
                    .chunkIndex(textChunk.getIndex())
                    .startChar(textChunk.getStartChar())
                    .endChar(textChunk.getEndChar())
                    .tokenCount(textChunk.getTokenCount())
                    .embedding(embedding)
                    .build();

            chunkRepository.save(chunk);
        }

        chunkRepository.flush();
        log.info(
                "Saved {} chunks with embeddings for document: {}", textChunks.size(), document.getId());
    }

    /**
     * Find document by ID and validate user access.
     *
     * @param documentId the document ID.
     * @param userId     the user ID.
     * @return the document entity.
     * @throws ResourceNotFoundException   if document not found.
     * @throws UnauthorizedAccessException if user doesn't have access.
     */
    private Document findDocumentByIdAndUser(UUID documentId, String userId) {
        Document document = documentRepository
                .findByIdAndIsActive(documentId, true)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Document not found with id: " + documentId));

        // Check user access (null userId means admin access)
        if (userId != null && !userId.equals(document.getUserId())) {
            throw new UnauthorizedAccessException(
                    "User " + userId + " is not authorized to access document " + documentId);
        }

        return document;
    }
}
