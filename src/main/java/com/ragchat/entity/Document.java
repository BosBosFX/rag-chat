package com.ragchat.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

/**
 * Entity representing a document in the knowledge base.
 *
 * <p>
 * Documents are the primary storage unit for RAG (Retrieval-Augmented
 * Generation) content. Each
 * document contains text content that will be chunked and embedded for semantic
 * search.
 */
@Entity
@Table(name = "documents", indexes = {
        @Index(name = "idx_documents_user_id", columnList = "user_id"),
        @Index(name = "idx_documents_is_active", columnList = "is_active"),
        @Index(name = "idx_documents_created_at", columnList = "created_at"),
        @Index(name = "idx_documents_source", columnList = "source")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "source", length = 255)
    private String source;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_type", length = 50)
    private String fileType;

    @Column(name = "file_size")
    private Long fileSize;

    @Type(JsonBinaryType.class)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "user_id", length = 255)
    private String userId;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 255)
    private String createdBy;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DocumentChunk> chunks = new ArrayList<>();

    /** Sets timestamps before persisting. */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
    }

    /** Updates the updated_at timestamp before updating. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Helper method to add a chunk to this document.
     *
     * @param chunk the chunk to add.
     */
    public void addChunk(DocumentChunk chunk) {
        chunks.add(chunk);
        chunk.setDocument(this);
    }

    /**
     * Helper method to remove a chunk from this document.
     *
     * @param chunk the chunk to remove.
     */
    public void removeChunk(DocumentChunk chunk) {
        chunks.remove(chunk);
        chunk.setDocument(null);
    }

    /**
     * Helper method to check if document has chunks.
     *
     * @return true if document has chunks, false otherwise.
     */
    public boolean hasChunks() {
        return chunks != null && !chunks.isEmpty();
    }

    /**
     * Helper method to get chunk count.
     *
     * @return number of chunks in this document.
     */
    public int getChunkCount() {
        return chunks != null ? chunks.size() : 0;
    }

    /**
     * Helper method to check if document has metadata.
     *
     * @return true if document has metadata, false otherwise.
     */
    public boolean hasMetadata() {
        return metadata != null && !metadata.isEmpty();
    }

    /** Helper method to soft delete the document. */
    public void softDelete() {
        this.isActive = false;
    }

    /** Helper method to restore a soft-deleted document. */
    public void restore() {
        this.isActive = true;
    }
}
