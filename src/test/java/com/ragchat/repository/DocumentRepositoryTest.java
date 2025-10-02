package com.ragchat.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ragchat.config.TestContainersConfig;
import com.ragchat.entity.Document;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = TestContainersConfig.Initializer.class)
@Import(TestContainersConfig.class)
@DisplayName("DocumentRepository Integration Tests")
class DocumentRepositoryTest {

    @Autowired
    private DocumentRepository documentRepository;

    private String userId;
    private Document doc1;
    private Document doc2;
    private Document doc3;

    @BeforeEach
    void setUp() {
        // Clean up any existing documents (e.g., from seed data)
        documentRepository.deleteAll();
        documentRepository.flush();

        userId = "user123";

        // Create test metadata
        Map<String, Object> metadata1 = new HashMap<>();
        metadata1.put("category", "education");
        metadata1.put("topic", "machine-learning");

        Map<String, Object> metadata2 = new HashMap<>();
        metadata2.put("category", "tutorial");
        metadata2.put("topic", "nlp");

        doc1 = Document.builder()
                .title("Machine Learning Basics")
                .content("Machine learning is a subset of AI that enables computers to learn.")
                .source("seeded")
                .fileName("ml_basics.txt")
                .fileType("text/plain")
                .fileSize(1000L)
                .metadata(metadata1)
                .userId(userId)
                .isActive(true)
                .build();
        doc1 = documentRepository.save(doc1);

        doc2 = Document.builder()
                .title("Natural Language Processing")
                .content("NLP focuses on the interaction between computers and human language.")
                .source("uploaded")
                .fileName("nlp_intro.txt")
                .fileType("text/plain")
                .fileSize(800L)
                .metadata(metadata2)
                .userId(userId)
                .isActive(true)
                .build();
        doc2 = documentRepository.save(doc2);

        doc3 = Document.builder()
                .title("Inactive Document")
                .content("This document is inactive.")
                .source("seeded")
                .isActive(false)
                .userId(userId)
                .build();
        doc3 = documentRepository.save(doc3);
    }

    @Test
    @DisplayName("save_withValidDocument_persistsSuccessfully")
    void save_withValidDocument_persistsSuccessfully() {
        // Arrange
        Document newDoc = Document.builder()
                .title("New Document")
                .content("Test content")
                .source("test")
                .isActive(true)
                .build();

        // Act
        Document saved = documentRepository.save(newDoc);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getIsActive()).isTrue();
    }

    @Test
    @DisplayName("findByIsActive_withActiveDocuments_returnsOnlyActive")
    void findByIsActive_withActiveDocuments_returnsOnlyActive() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.findByIsActive(true, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting("isActive").containsOnly(true);
        assertThat(result.getContent())
                .extracting("title")
                .contains("Machine Learning Basics", "Natural Language Processing");
    }

    @Test
    @DisplayName("findByUserIdAndIsActive_withUserDocuments_returnsUserDocuments")
    void findByUserIdAndIsActive_withUserDocuments_returnsUserDocuments() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.findByUserIdAndIsActive(userId, true, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting("userId").containsOnly(userId);
    }

    @Test
    @DisplayName("findByIdAndIsActive_withActiveDocument_returnsDocument")
    void findByIdAndIsActive_withActiveDocument_returnsDocument() {
        // Act
        Optional<Document> result = documentRepository.findByIdAndIsActive(doc1.getId(), true);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Machine Learning Basics");
    }

    @Test
    @DisplayName("findByIdAndIsActive_withInactiveDocument_returnsEmpty")
    void findByIdAndIsActive_withInactiveDocument_returnsEmpty() {
        // Act
        Optional<Document> result = documentRepository.findByIdAndIsActive(doc3.getId(), true);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByIdAndUserIdAndIsActive_withCorrectUser_returnsDocument")
    void findByIdAndUserIdAndIsActive_withCorrectUser_returnsDocument() {
        // Act
        Optional<Document> result = documentRepository.findByIdAndUserIdAndIsActive(doc1.getId(), userId, true);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("findByIdAndUserIdAndIsActive_withDifferentUser_returnsEmpty")
    void findByIdAndUserIdAndIsActive_withDifferentUser_returnsEmpty() {
        // Act
        Optional<Document> result = documentRepository.findByIdAndUserIdAndIsActive(doc1.getId(), "differentUser",
                true);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("searchDocuments_withMatchingTitle_returnsDocuments")
    void searchDocuments_withMatchingTitle_returnsDocuments() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.searchDocuments("Machine", pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).contains("Machine Learning");
    }

    @Test
    @DisplayName("searchDocuments_withMatchingContent_returnsDocuments")
    void searchDocuments_withMatchingContent_returnsDocuments() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.searchDocuments("language", pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).contains("Natural Language");
    }

    @Test
    @DisplayName("findByUserIdWithFilters_withAllFilters_returnsFilteredDocuments")
    void findByUserIdWithFilters_withAllFilters_returnsFilteredDocuments() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.findByUserIdWithFilters(userId, "seeded", "Machine", pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSource()).isEqualTo("seeded");
        assertThat(result.getContent().get(0).getTitle()).contains("Machine");
    }

    @Test
    @DisplayName("findByUserIdWithFilters_withNullFilters_returnsAllActiveDocuments")
    void findByUserIdWithFilters_withNullFilters_returnsAllActiveDocuments() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<Document> result = documentRepository.findByUserIdWithFilters(userId, null, null, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("countActiveDocuments_returnsCorrectCount")
    void countActiveDocuments_returnsCorrectCount() {
        // Act
        long count = documentRepository.countActiveDocuments();

        // Assert
        assertThat(count).isEqualTo(2L); // doc1 and doc2 are active
    }

    @Test
    @DisplayName("countByUserIdAndIsActive_returnsCorrectCount")
    void countByUserIdAndIsActive_returnsCorrectCount() {
        // Act
        long count = documentRepository.countByUserIdAndIsActive(userId, true);

        // Assert
        assertThat(count).isEqualTo(2L);
    }

    @Test
    @DisplayName("countBySourceAndIsActive_returnsCorrectCount")
    void countBySourceAndIsActive_returnsCorrectCount() {
        // Act
        long count = documentRepository.countBySourceAndIsActive("seeded", true);

        // Assert
        assertThat(count).isEqualTo(1L); // Only doc1 is seeded and active
    }

    @Test
    @DisplayName("existsByIdAndIsActive_withActiveDocument_returnsTrue")
    void existsByIdAndIsActive_withActiveDocument_returnsTrue() {
        // Act
        boolean exists = documentRepository.existsByIdAndIsActive(doc1.getId(), true);

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByIdAndIsActive_withInactiveDocument_returnsFalse")
    void existsByIdAndIsActive_withInactiveDocument_returnsFalse() {
        // Act
        boolean exists = documentRepository.existsByIdAndIsActive(doc3.getId(), true);

        // Assert
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("findBySourceAndIsActive_withMatchingSource_returnsDocuments")
    void findBySourceAndIsActive_withMatchingSource_returnsDocuments() {
        // Act
        List<Document> result = documentRepository.findBySourceAndIsActive("uploaded", true);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Natural Language Processing");
    }

    @Test
    @DisplayName("softDelete_updatesIsActiveFlag")
    void softDelete_updatesIsActiveFlag() {
        // Act
        doc1.softDelete();
        documentRepository.save(doc1);
        documentRepository.flush();

        // Assert
        Optional<Document> result = documentRepository.findById(doc1.getId());
        assertThat(result).isPresent();
        assertThat(result.get().getIsActive()).isFalse();
    }

    @Test
    @DisplayName("restore_resetsIsActiveFlag")
    void restore_resetsIsActiveFlag() {
        // Arrange
        doc3.restore();
        documentRepository.save(doc3);
        documentRepository.flush();

        // Act
        Optional<Document> result = documentRepository.findByIdAndIsActive(doc3.getId(), true);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getIsActive()).isTrue();
    }

    @Test
    @DisplayName("hasMetadata_withMetadata_returnsTrue")
    void hasMetadata_withMetadata_returnsTrue() {
        // Assert
        assertThat(doc1.hasMetadata()).isTrue();
    }

    @Test
    @DisplayName("hasChunks_withNoChunks_returnsFalse")
    void hasChunks_withNoChunks_returnsFalse() {
        // Assert
        assertThat(doc1.hasChunks()).isFalse();
        assertThat(doc1.getChunkCount()).isZero();
    }
}
