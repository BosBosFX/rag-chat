package com.ragchat.repository;

import com.ragchat.entity.ChatSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("ChatSessionRepository Integration Tests")
class ChatSessionRepositoryTest {

    @Autowired
    private ChatSessionRepository sessionRepository;

    private String userId;
    private ChatSession session1;
    private ChatSession session2;

    @BeforeEach
    void setUp() {
        userId = "user123";

        session1 = ChatSession.builder()
                .userId(userId)
                .sessionName("First Session")
                .isFavorite(false)
                .build();
        session1 = sessionRepository.save(session1);

        session2 = ChatSession.builder()
                .userId(userId)
                .sessionName("Second Session")
                .isFavorite(true)
                .build();
        session2 = sessionRepository.save(session2);
    }

    @Test
    @DisplayName("findByUserIdAndDeletedAtIsNull_withExistingSessions_returnsSessions")
    void findByUserIdAndDeletedAtIsNull_withExistingSessions_returnsSessions() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatSession> result = sessionRepository.findByUserIdAndDeletedAtIsNull(userId, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting("userId").containsOnly(userId);
    }

    @Test
    @DisplayName("findByIdAndUserIdAndDeletedAtIsNull_withExistingSession_returnsSession")
    void findByIdAndUserIdAndDeletedAtIsNull_withExistingSession_returnsSession() {
        // Act
        Optional<ChatSession> result = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(
                session1.getId(), userId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getSessionName()).isEqualTo("First Session");
    }

    @Test
    @DisplayName("findByIdAndUserIdAndDeletedAtIsNull_whenDeleted_returnsEmpty")
    void findByIdAndUserIdAndDeletedAtIsNull_whenDeleted_returnsEmpty() {
        // Arrange
        session1.setDeletedAt(LocalDateTime.now());
        sessionRepository.save(session1);

        // Act
        Optional<ChatSession> result = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(
                session1.getId(), userId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByUserIdWithFilters_withSearchTerm_returnsMatchingSessions")
    void findByUserIdWithFilters_withSearchTerm_returnsMatchingSessions() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatSession> result = sessionRepository.findByUserIdWithFilters(
                userId, null, "First", pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSessionName()).contains("First");
    }

    @Test
    @DisplayName("findByUserIdWithFilters_withFavoriteFilter_returnsOnlyFavorites")
    void findByUserIdWithFilters_withFavoriteFilter_returnsOnlyFavorites() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatSession> result = sessionRepository.findByUserIdWithFilters(
                userId, true, null, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getIsFavorite()).isTrue();
    }

    @Test
    @DisplayName("softDeleteSession_withExistingSession_updatesDeletedAt")
    void softDeleteSession_withExistingSession_updatesDeletedAt() {
        // Act
        int updated = sessionRepository.softDeleteSession(
                session1.getId(), userId, LocalDateTime.now());

        // Assert
        assertThat(updated).isEqualTo(1);

        Optional<ChatSession> result = sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(
                session1.getId(), userId);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("existsByIdAndUserIdAndDeletedAtIsNull_withExistingSession_returnsTrue")
    void existsByIdAndUserIdAndDeletedAtIsNull_withExistingSession_returnsTrue() {
        // Act
        boolean exists = sessionRepository.existsByIdAndUserIdAndDeletedAtIsNull(
                session1.getId(), userId);

        // Assert
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByIdAndUserIdAndDeletedAtIsNull_withDifferentUser_returnsFalse")
    void existsByIdAndUserIdAndDeletedAtIsNull_withDifferentUser_returnsFalse() {
        // Act
        boolean exists = sessionRepository.existsByIdAndUserIdAndDeletedAtIsNull(
                session1.getId(), "differentUser");

        // Assert
        assertThat(exists).isFalse();
    }
}
