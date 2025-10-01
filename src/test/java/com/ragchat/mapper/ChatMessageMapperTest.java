package com.ragchat.mapper;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.entity.ChatMessage;
import com.ragchat.entity.ChatSession;
import com.ragchat.entity.MessageSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = { ChatMessageMapperImpl.class })
@DisplayName("ChatMessageMapper Unit Tests")
class ChatMessageMapperTest {

    @Autowired
    private ChatMessageMapper mapper;

    private ChatMessage message;
    private ChatSession session;
    private CreateMessageRequest request;

    @BeforeEach
    void setUp() {
        session = ChatSession.builder()
                .id(UUID.randomUUID())
                .userId("user123")
                .sessionName("Test Session")
                .build();

        Map<String, Object> context = new HashMap<>();
        context.put("source", "test");

        message = ChatMessage.builder()
                .id(UUID.randomUUID())
                .session(session)
                .sender(MessageSender.USER)
                .content("Hello!")
                .retrievedContext(context)
                .createdAt(LocalDateTime.now())
                .build();

        request = CreateMessageRequest.builder()
                .sender(MessageSender.ASSISTANT)
                .content("Hi there!")
                .retrievedContext(context)
                .build();
    }

    @Test
    @DisplayName("toDTO_withValidEntity_convertsSuccessfully")
    void toDTO_withValidEntity_convertsSuccessfully() {
        // Act
        MessageDTO dto = mapper.toDTO(message);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(message.getId());
        assertThat(dto.getSessionId()).isEqualTo(session.getId());
        assertThat(dto.getSender()).isEqualTo(message.getSender());
        assertThat(dto.getContent()).isEqualTo(message.getContent());
        assertThat(dto.getRetrievedContext()).isEqualTo(message.getRetrievedContext());
        assertThat(dto.getCreatedAt()).isEqualTo(message.getCreatedAt());
    }

    @Test
    @DisplayName("toEntity_withValidRequest_convertsSuccessfully")
    void toEntity_withValidRequest_convertsSuccessfully() {
        // Act
        ChatMessage entity = mapper.toEntity(request);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getSender()).isEqualTo(request.getSender());
        assertThat(entity.getContent()).isEqualTo(request.getContent());
        assertThat(entity.getRetrievedContext()).isEqualTo(request.getRetrievedContext());
        assertThat(entity.getId()).isNull(); // Not set by mapper
        assertThat(entity.getSession()).isNull(); // Not set by mapper
    }

    @Test
    @DisplayName("toDTOList_withValidList_convertsSuccessfully")
    void toDTOList_withValidList_convertsSuccessfully() {
        // Arrange
        ChatMessage message2 = ChatMessage.builder()
                .id(UUID.randomUUID())
                .session(session)
                .sender(MessageSender.ASSISTANT)
                .content("Response")
                .createdAt(LocalDateTime.now())
                .build();

        // Act
        List<MessageDTO> dtos = mapper.toDTOList(List.of(message, message2));

        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getSender()).isEqualTo(MessageSender.USER);
        assertThat(dtos.get(1).getSender()).isEqualTo(MessageSender.ASSISTANT);
    }

    @Test
    @DisplayName("toDTO_withNullContext_handlesGracefully")
    void toDTO_withNullContext_handlesGracefully() {
        // Arrange
        message.setRetrievedContext(null);

        // Act
        MessageDTO dto = mapper.toDTO(message);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getRetrievedContext()).isNull();
    }

    @Test
    @DisplayName("toDTO_withNullEntity_returnsNull")
    void toDTO_withNullEntity_returnsNull() {
        // Act
        MessageDTO dto = mapper.toDTO(null);

        // Assert
        assertThat(dto).isNull();
    }
}
