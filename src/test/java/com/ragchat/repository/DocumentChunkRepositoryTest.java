package com.ragchat.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragchat.config.TestContainersConfig;
import com.ragchat.entity.Document;
import com.ragchat.entity.DocumentChunk;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = TestContainersConfig.Initializer.class)
@Import(TestContainersConfig.class)
@DisplayName("DocumentChunkRepository Integration Tests")
class DocumentChunkRepositoryTest {

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private DocumentRepository documentRepository;

    private Document document;
    private DocumentChunk chunk1;
    private DocumentChunk chunk2;
    private DocumentChunk chunk3;

    @BeforeEach
    void setUp() {
        // Create test document
        document = Document.builder()
                .title("Test Document")
                .content("This is a test document for chunk testing.")
                .source("test")
                .isActive(true)
                .build();
        document = documentRepository.save(document);

        // Create test chunks with mock embeddings
        chunk1 = DocumentChunk.builder()
                .document(document)
                .chunkText("This is the first chunk about machine learning.")
                .chunkIndex(0)
                .startChar(0)
                .endChar(50)
                .tokenCount(10)
                .embedding(createMockEmbedding(1.0f, 0.0f, 0.0f))
                .build();
        chunk1 = chunkRepository.save(chunk1);

        chunk2 = DocumentChunk.builder()
                .document(document)
                .chunkText("This is the second chunk about natural language processing.")
                .chunkIndex(1)
                .startChar(50)
                .endChar(110)
                .tokenCount(11)
                .embedding(createMockEmbedding(0.0f, 1.0f, 0.0f))
                .build();
        chunk2 = chunkRepository.save(chunk2);

        chunk3 = DocumentChunk.builder()
                .document(document)
                .chunkText("This is the third chunk about deep learning.")
                .chunkIndex(2)
                .startChar(110)
                .endChar(160)
                .tokenCount(9)
                .embedding(null) // No embedding yet
                .build();
        chunk3 = chunkRepository.save(chunk3);
    }

    /**
     * Helper method to create a mock 384-dimensional embedding.
     *
     * @param values first few values, rest filled with 0.0f.
     * @return 384-dimensional float array.
     */
    private float[] createMockEmbedding(float... values) {
        float[] embedding = new float[384];
        for (int i = 0; i < values.length && i < 384; i++) {
            embedding[i] = values[i];
        }
        return embedding;
    }

    /**
     * Convert float array to pgvector string format "[0.1, 0.2, ...]".
     *
     * @param embedding float array.
     * @return string representation for SQL.
     */
    private String embeddingToString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0)
                sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Test
    @DisplayName("save_withValidChunk_persistsSuccessfully")
    void save_withValidChunk_persistsSuccessfully() {
        // Arrange
        DocumentChunk newChunk = DocumentChunk.builder()
                .document(document)
                .chunkText("New chunk text")
                .chunkIndex(3)
                .embedding(createMockEmbedding(0.5f, 0.5f, 0.5f))
                .build();

        // Act
        DocumentChunk saved = chunkRepository.save(newChunk);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getDocument()).isNotNull();
    }

    @Test
    @DisplayName("findByDocumentIdOrderByChunkIndexAsc_returnsChunksInOrder")
    void findByDocumentIdOrderByChunkIndexAsc_returnsChunksInOrder() {
        // Act
        List<DocumentChunk> result = chunkRepository.findByDocumentIdOrderByChunkIndexAsc(document.getId());

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getChunkIndex()).isEqualTo(0);
        assertThat(result.get(1).getChunkIndex()).isEqualTo(1);
        assertThat(result.get(2).getChunkIndex()).isEqualTo(2);
    }

    @Test
    @DisplayName("countByDocumentId_returnsCorrectCount")
    void countByDocumentId_returnsCorrectCount() {
        // Act
        long count = chunkRepository.countByDocumentId(document.getId());

        // Assert
        assertThat(count).isEqualTo(3L);
    }

    @Test
    @DisplayName("findTopKSimilarChunks_withQueryEmbedding_returnsTopChunks")
    void findTopKSimilarChunks_withQueryEmbedding_returnsTopChunks() {
        // Arrange - Query embedding similar to chunk1
        float[] queryEmbedding = createMockEmbedding(0.9f, 0.1f, 0.0f);
        String queryEmbeddingStr = embeddingToString(queryEmbedding);

        // Act
        List<Object[]> results = chunkRepository.findTopKSimilarChunks(queryEmbeddingStr, 2);

        // Assert
        assertThat(results).isNotEmpty();
        assertThat(results.size()).isLessThanOrEqualTo(2); // max 2 results (chunk3 has no embedding)
    }

    @Test
    @DisplayName("findSimilarChunks_withHighThreshold_returnsMatchingChunks")
    void findSimilarChunks_withHighThreshold_returnsMatchingChunks() {
        // Arrange - Query embedding similar to chunk1
        float[] queryEmbedding = createMockEmbedding(1.0f, 0.0f, 0.0f);
        String queryEmbeddingStr = embeddingToString(queryEmbedding);

        // Act - High threshold will match exact or very similar embeddings
        List<Object[]> results = chunkRepository.findSimilarChunks(queryEmbeddingStr, 0.9, 5);

        // Assert
        assertThat(results).isNotEmpty();
        // Verify result structure: [id, document_id, chunk_text, chunk_index,
        // token_count, similarity]
        Object[] firstResult = results.get(0);
        assertThat(firstResult).hasSize(6);
        assertThat(firstResult[0]).isInstanceOf(UUID.class); // chunk id
        assertThat(firstResult[1]).isInstanceOf(UUID.class); // document id
        assertThat(firstResult[2]).isInstanceOf(String.class); // chunk text
        assertThat(firstResult[3]).isInstanceOf(Integer.class); // chunk index
    }

    @Test
    @DisplayName("findSimilarChunks_withLowThreshold_returnsMultipleChunks")
    void findSimilarChunks_withLowThreshold_returnsMultipleChunks() {
        // Arrange
        float[] queryEmbedding = createMockEmbedding(0.5f, 0.5f, 0.0f);
        String queryEmbeddingStr = embeddingToString(queryEmbedding);

        // Act - Low threshold should match both chunk1 and chunk2
        List<Object[]> results = chunkRepository.findSimilarChunks(queryEmbeddingStr, 0.1, 10);

        // Assert
        assertThat(results).hasSize(2); // chunk1 and chunk2 (chunk3 has no embedding)
    }

    @Test
    @DisplayName("findSimilarChunksInDocuments_withSpecificDocuments_returnsFilteredChunks")
    void findSimilarChunksInDocuments_withSpecificDocuments_returnsFilteredChunks() {
        // Arrange
        float[] queryEmbedding = createMockEmbedding(0.5f, 0.5f, 0.0f);
        String queryEmbeddingStr = embeddingToString(queryEmbedding);
        List<UUID> documentIds = Arrays.asList(document.getId());

        // Act
        List<Object[]> results = chunkRepository.findSimilarChunksInDocuments(queryEmbeddingStr, documentIds, 0.1, 10);

        // Assert
        assertThat(results).isNotEmpty();
        assertThat(results.size()).isLessThanOrEqualTo(2); // Only chunks from specified document
    }

    @Test
    @DisplayName("getAverageSimilarityScore_withEmbeddedChunks_returnsValidScore")
    void getAverageSimilarityScore_withEmbeddedChunks_returnsValidScore() {
        // Arrange
        float[] queryEmbedding = createMockEmbedding(0.5f, 0.5f, 0.0f);
        String queryEmbeddingStr = embeddingToString(queryEmbedding);

        // Act
        Double avgScore = chunkRepository.getAverageSimilarityScore(queryEmbeddingStr, 2);

        // Assert - Can be null if no chunks with embeddings exist
        if (avgScore != null) {
            assertThat(avgScore).isBetween(0.0, 1.0);
        }
    }

    @Test
    @DisplayName("countChunksWithEmbeddings_returnsCorrectCount")
    void countChunksWithEmbeddings_returnsCorrectCount() {
        // Act
        long count = chunkRepository.countChunksWithEmbeddings();

        // Assert
        assertThat(count).isEqualTo(2L); // chunk1 and chunk2 have embeddings
    }

    @Test
    @DisplayName("countChunksWithoutEmbeddings_returnsCorrectCount")
    void countChunksWithoutEmbeddings_returnsCorrectCount() {
        // Act
        long count = chunkRepository.countChunksWithoutEmbeddings();

        // Assert
        assertThat(count).isEqualTo(1L); // chunk3 has no embedding
    }

    @Test
    @DisplayName("deleteByDocumentId_deletesAllChunks")
    void deleteByDocumentId_deletesAllChunks() {
        // Arrange
        UUID documentId = document.getId();
        long initialCount = chunkRepository.countByDocumentId(documentId);

        // Act
        chunkRepository.deleteByDocumentId(documentId);
        chunkRepository.flush();

        // Assert
        long finalCount = chunkRepository.countByDocumentId(documentId);
        assertThat(initialCount).isEqualTo(3L);
        assertThat(finalCount).isZero();
    }

    @Test
    @DisplayName("hasEmbedding_withEmbedding_returnsTrue")
    void hasEmbedding_withEmbedding_returnsTrue() {
        // Assert
        assertThat(chunk1.hasEmbedding()).isTrue();
        assertThat(chunk3.hasEmbedding()).isFalse();
    }

    @Test
    @DisplayName("getEmbeddingDimension_returns384")
    void getEmbeddingDimension_returns384() {
        // Assert
        assertThat(chunk1.getEmbeddingDimension()).isEqualTo(384);
        assertThat(chunk3.getEmbeddingDimension()).isZero();
    }

    @Test
    @DisplayName("getChunkLength_returnsCorrectLength")
    void getChunkLength_returnsCorrectLength() {
        // Assert
        assertThat(chunk1.getChunkLength()).isGreaterThan(0);
        assertThat(chunk1.getChunkLength()).isEqualTo(chunk1.getChunkText().length());
    }

    @Test
    @DisplayName("getCharacterRange_returnsFormattedRange")
    void getCharacterRange_returnsFormattedRange() {
        // Assert
        assertThat(chunk1.getCharacterRange()).isEqualTo("0-50");
        assertThat(chunk2.getCharacterRange()).isEqualTo("50-110");
    }

    @Test
    @DisplayName("isValidEmbeddingDimension_with384_returnsTrue")
    void isValidEmbeddingDimension_with384_returnsTrue() {
        // Assert
        assertThat(chunk1.isValidEmbeddingDimension(384)).isTrue();
        assertThat(chunk1.isValidEmbeddingDimension(512)).isFalse();
        assertThat(chunk3.isValidEmbeddingDimension(384)).isFalse(); // no embedding
    }

    @Test
    @DisplayName("cascadeDelete_whenDocumentDeleted_deletesChunks")
    void cascadeDelete_whenDocumentDeleted_deletesChunks() {
        // Arrange
        UUID documentId = document.getId();
        long initialChunkCount = chunkRepository.countByDocumentId(documentId);

        // Act
        documentRepository.delete(document);
        documentRepository.flush();

        // Assert
        long finalChunkCount = chunkRepository.countByDocumentId(documentId);
        assertThat(initialChunkCount).isEqualTo(3L);
        assertThat(finalChunkCount).isZero();
    }
}
