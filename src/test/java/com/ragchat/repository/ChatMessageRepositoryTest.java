package com.ragchat.repository;

import com.ragchat.entity.ChatMessage;
import com.ragchat.entity.ChatSession;
import com.ragchat.entity.MessageSender;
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

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("ChatMessageRepository Integration Tests")
class ChatMessageRepositoryTest {

    @Autowired
    private ChatMessageRepository messageRepository;

    @Autowired
    private ChatSessionRepository sessionRepository;

    private ChatSession session;
    private ChatMessage message1;
    private ChatMessage message2;

    @BeforeEach
    void setUp() {
        // Create session
        session = ChatSession.builder()
                .userId("user123")
                .sessionName("Test Session")
                .isFavorite(false)
                .build();
        session = sessionRepository.save(session);

        // Create messages
        Map<String, Object> context = new HashMap<>();
        context.put("source", "test");

        message1 = ChatMessage.builder()
                .session(session)
                .sender(MessageSender.USER)
                .content("Hello!")
                .retrievedContext(context)
                .build();
        message1 = messageRepository.save(message1);

        // Small delay to ensure different timestamps
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        message2 = ChatMessage.builder()
                .session(session)
                .sender(MessageSender.ASSISTANT)
                .content("Hi there!")
                .build();
        message2 = messageRepository.save(message2);
    }

    @Test
    @DisplayName("findBySessionIdOrderByCreatedAtAsc_returnsMessagesInOrder")
    void findBySessionIdOrderByCreatedAtAsc_returnsMessagesInOrder() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatMessage> result = messageRepository.findBySessionIdOrderByCreatedAtAsc(
                session.getId(), pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getSender()).isEqualTo(MessageSender.USER);
        assertThat(result.getContent().get(1).getSender()).isEqualTo(MessageSender.ASSISTANT);
    }

    @Test
    @DisplayName("findBySessionIdOrderByCreatedAtDesc_returnsMessagesInReverseOrder")
    void findBySessionIdOrderByCreatedAtDesc_returnsMessagesInReverseOrder() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatMessage> result = messageRepository.findBySessionIdOrderByCreatedAtDesc(
                session.getId(), pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getSender()).isEqualTo(MessageSender.ASSISTANT);
        assertThat(result.getContent().get(1).getSender()).isEqualTo(MessageSender.USER);
    }

    @Test
    @DisplayName("countBySessionId_returnsCorrectCount")
    void countBySessionId_returnsCorrectCount() {
        // Act
        Long count = messageRepository.countBySessionId(session.getId());

        // Assert
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("findBySessionIdAndUserId_withValidUser_returnsMessages")
    void findBySessionIdAndUserId_withValidUser_returnsMessages() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatMessage> result = messageRepository.findBySessionIdAndUserId(
                session.getId(), session.getUserId(), pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("findBySessionIdAndUserId_withWrongUser_returnsEmpty")
    void findBySessionIdAndUserId_withWrongUser_returnsEmpty() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        Page<ChatMessage> result = messageRepository.findBySessionIdAndUserId(
                session.getId(), "differentUser", pageable);

        // Assert
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    @DisplayName("cascadeDelete_whenSessionDeleted_deletesMessages")
    void cascadeDelete_whenSessionDeleted_deletesMessages() {
        // Arrange
        Long initialCount = messageRepository.countBySessionId(session.getId());
        assertThat(initialCount).isEqualTo(2);

        // Act
        sessionRepository.delete(session);

        // Assert
        Long finalCount = messageRepository.countBySessionId(session.getId());
        assertThat(finalCount).isEqualTo(0);
    }

    @Test
    @DisplayName("save_withJSONBContext_persistsCorrectly")
    void save_withJSONBContext_persistsCorrectly() {
        // Arrange
        Map<String, Object> context = new HashMap<>();
        context.put("source", "api");
        context.put("data", Map.of("key", "value", "number", 123));

        ChatMessage message = ChatMessage.builder()
                .session(session)
                .sender(MessageSender.USER)
                .content("Test with complex context")
                .retrievedContext(context)
                .build();

        // Act
        ChatMessage saved = messageRepository.save(message);

        // Assert
        assertThat(saved.getRetrievedContext()).isNotNull();
        assertThat(saved.getRetrievedContext()).containsKey("source");
        assertThat(saved.getRetrievedContext()).containsKey("data");
    }
}
