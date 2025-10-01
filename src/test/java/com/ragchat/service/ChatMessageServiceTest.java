package com.ragchat.service;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.entity.ChatMessage;
import com.ragchat.entity.ChatSession;
import com.ragchat.entity.MessageSender;
import com.ragchat.exception.ContextSizeExceededException;
import com.ragchat.exception.ResourceNotFoundException;
import com.ragchat.mapper.ChatMessageMapper;
import com.ragchat.repository.ChatMessageRepository;
import com.ragchat.repository.ChatSessionRepository;
import com.ragchat.service.impl.ChatMessageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatMessageService Unit Tests")
class ChatMessageServiceTest {

    @Mock
    private ChatMessageRepository messageRepository;

    @Mock
    private ChatSessionRepository sessionRepository;

    @Mock
    private ChatMessageMapper messageMapper;

    @InjectMocks
    private ChatMessageServiceImpl messageService;

    private UUID sessionId;
    private UUID messageId;
    private String userId;
    private ChatSession session;
    private ChatMessage message;
    private MessageDTO messageDTO;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        messageId = UUID.randomUUID();
        userId = "user123";

        session = ChatSession.builder()
                .id(sessionId)
                .userId(userId)
                .sessionName("Test Session")
                .isFavorite(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        message = ChatMessage.builder()
                .id(messageId)
                .session(session)
                .sender(MessageSender.USER)
                .content("Hello!")
                .createdAt(LocalDateTime.now())
                .build();

        messageDTO = MessageDTO.builder()
                .id(messageId)
                .sessionId(sessionId)
                .sender(MessageSender.USER)
                .content("Hello!")
                .createdAt(message.getCreatedAt())
                .build();
    }

    @Test
    @DisplayName("createMessage_withValidData_returnsMessageDTO")
    void createMessage_withValidData_returnsMessageDTO() {
        // Arrange
        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content("Hello!")
                .build();

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(messageMapper.toEntity(request)).thenReturn(message);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(message);
        when(messageMapper.toDTO(message)).thenReturn(messageDTO);

        // Act
        MessageDTO result = messageService.createMessage(sessionId, userId, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getSender()).isEqualTo(MessageSender.USER);
        assertThat(result.getContent()).isEqualTo("Hello!");

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(messageRepository).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("createMessage_whenSessionNotFound_throwsResourceNotFoundException")
    void createMessage_whenSessionNotFound_throwsResourceNotFoundException() {
        // Arrange
        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content("Hello!")
                .build();

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> messageService.createMessage(sessionId, userId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Session not found");

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(messageRepository, never()).save(any());
    }

    @Test
    @DisplayName("createMessage_withSmallContext_savesSuccessfully")
    void createMessage_withSmallContext_savesSuccessfully() {
        // Arrange
        Map<String, Object> context = new HashMap<>();
        context.put("source", "test");
        context.put("data", "sample");

        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content("Hello!")
                .retrievedContext(context)
                .build();

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(messageMapper.toEntity(request)).thenReturn(message);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(message);
        when(messageMapper.toDTO(message)).thenReturn(messageDTO);

        // Act
        MessageDTO result = messageService.createMessage(sessionId, userId, request);

        // Assert
        assertThat(result).isNotNull();
        verify(messageRepository).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("getMessageHistory_withPagination_returnsPagedResults")
    void getMessageHistory_withPagination_returnsPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<ChatMessage> messagePage = new PageImpl<>(List.of(message));

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(messageRepository.findBySessionIdAndUserId(sessionId, userId, pageable))
                .thenReturn(messagePage);
        when(messageMapper.toDTO(message)).thenReturn(messageDTO);

        // Act
        Page<MessageDTO> result = messageService.getMessageHistory(sessionId, userId, pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getContent()).isEqualTo("Hello!");

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(messageRepository).findBySessionIdAndUserId(sessionId, userId, pageable);
    }

    @Test
    @DisplayName("getMessageHistory_whenSessionNotFound_throwsResourceNotFoundException")
    void getMessageHistory_whenSessionNotFound_throwsResourceNotFoundException() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> messageService.getMessageHistory(sessionId, userId, pageable))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Session not found");

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(messageRepository, never()).findBySessionIdAndUserId(any(), any(), any());
    }
}
