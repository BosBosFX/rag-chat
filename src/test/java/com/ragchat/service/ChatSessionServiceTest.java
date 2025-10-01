package com.ragchat.service;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.request.RenameSessionRequest;
import com.ragchat.dto.request.SetFavoriteRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.entity.ChatSession;
import com.ragchat.exception.ResourceNotFoundException;
import com.ragchat.exception.UnauthorizedAccessException;
import com.ragchat.mapper.ChatSessionMapper;
import com.ragchat.repository.ChatSessionRepository;
import com.ragchat.service.impl.ChatSessionServiceImpl;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatSessionService Unit Tests")
class ChatSessionServiceTest {

    @Mock
    private ChatSessionRepository sessionRepository;

    @Mock
    private ChatSessionMapper sessionMapper;

    @InjectMocks
    private ChatSessionServiceImpl sessionService;

    private UUID sessionId;
    private String userId;
    private ChatSession session;
    private SessionDTO sessionDTO;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        userId = "user123";

        session = ChatSession.builder()
                .id(sessionId)
                .userId(userId)
                .sessionName("Test Session")
                .isFavorite(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sessionDTO = SessionDTO.builder()
                .id(sessionId)
                .userId(userId)
                .sessionName("Test Session")
                .isFavorite(false)
                .messageCount(0L)
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    @Test
    @DisplayName("createSession_withValidData_returnsSessionDTO")
    void createSession_withValidData_returnsSessionDTO() {
        // Arrange
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId(userId)
                .sessionName("Test Session")
                .build();

        when(sessionMapper.toEntity(request)).thenReturn(session);
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(session);
        when(sessionMapper.toDTO(session)).thenReturn(sessionDTO);

        // Act
        SessionDTO result = sessionService.createSession(request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getSessionName()).isEqualTo("Test Session");

        verify(sessionMapper).toEntity(request);
        verify(sessionRepository).save(any(ChatSession.class));
        verify(sessionMapper).toDTO(session);
    }

    @Test
    @DisplayName("getUserSessions_withPagination_returnsPagedResults")
    void getUserSessions_withPagination_returnsPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<ChatSession> sessionPage = new PageImpl<>(List.of(session));

        when(sessionRepository.findByUserIdWithFilters(userId, null, null, pageable))
                .thenReturn(sessionPage);
        when(sessionMapper.toDTO(session)).thenReturn(sessionDTO);

        // Act
        Page<SessionDTO> result = sessionService.getUserSessions(userId, null, null, pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUserId()).isEqualTo(userId);

        verify(sessionRepository).findByUserIdWithFilters(userId, null, null, pageable);
    }

    @Test
    @DisplayName("getSessionById_whenExists_returnsSessionDTO")
    void getSessionById_whenExists_returnsSessionDTO() {
        // Arrange
        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionMapper.toDTO(session)).thenReturn(sessionDTO);

        // Act
        SessionDTO result = sessionService.getSessionById(sessionId, userId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(sessionId);

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(sessionMapper).toDTO(session);
    }

    @Test
    @DisplayName("getSessionById_whenNotFound_throwsResourceNotFoundException")
    void getSessionById_whenNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sessionService.getSessionById(sessionId, userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Session not found");

        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(sessionMapper, never()).toDTO(any());
    }

    @Test
    @DisplayName("renameSession_withValidData_updatesAndReturnsSessionDTO")
    void renameSession_withValidData_updatesAndReturnsSessionDTO() {
        // Arrange
        RenameSessionRequest request = RenameSessionRequest.builder()
                .sessionName("Updated Session Name")
                .build();

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(session)).thenReturn(session);
        when(sessionMapper.toDTO(session)).thenReturn(sessionDTO);

        // Act
        SessionDTO result = sessionService.renameSession(sessionId, userId, request);

        // Assert
        assertThat(result).isNotNull();
        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(sessionRepository).save(session);
        assertThat(session.getSessionName()).isEqualTo("Updated Session Name");
    }

    @Test
    @DisplayName("setFavorite_withValidData_updatesAndReturnsSessionDTO")
    void setFavorite_withValidData_updatesAndReturnsSessionDTO() {
        // Arrange
        SetFavoriteRequest request = SetFavoriteRequest.builder()
                .isFavorite(true)
                .build();

        when(sessionRepository.findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(session)).thenReturn(session);
        when(sessionMapper.toDTO(session)).thenReturn(sessionDTO);

        // Act
        SessionDTO result = sessionService.setFavorite(sessionId, userId, request);

        // Assert
        assertThat(result).isNotNull();
        verify(sessionRepository).findByIdAndUserIdAndDeletedAtIsNull(sessionId, userId);
        verify(sessionRepository).save(session);
        assertThat(session.getIsFavorite()).isTrue();
    }

    @Test
    @DisplayName("softDeleteSession_whenExists_deletesSuccessfully")
    void softDeleteSession_whenExists_deletesSuccessfully() {
        // Arrange
        when(sessionRepository.softDeleteSession(eq(sessionId), eq(userId), any(LocalDateTime.class)))
                .thenReturn(1);

        // Act
        sessionService.softDeleteSession(sessionId, userId);

        // Assert
        verify(sessionRepository).softDeleteSession(eq(sessionId), eq(userId), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("softDeleteSession_whenNotFound_throwsResourceNotFoundException")
    void softDeleteSession_whenNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(sessionRepository.softDeleteSession(eq(sessionId), eq(userId), any(LocalDateTime.class)))
                .thenReturn(0);

        // Act & Assert
        assertThatThrownBy(() -> sessionService.softDeleteSession(sessionId, userId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(sessionRepository).softDeleteSession(eq(sessionId), eq(userId), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("hardDeleteSession_whenExists_deletesSuccessfully")
    void hardDeleteSession_whenExists_deletesSuccessfully() {
        // Arrange
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        doNothing().when(sessionRepository).delete(session);

        // Act
        sessionService.hardDeleteSession(sessionId, userId);

        // Assert
        verify(sessionRepository).findById(sessionId);
        verify(sessionRepository).delete(session);
    }

    @Test
    @DisplayName("hardDeleteSession_whenNotFound_throwsResourceNotFoundException")
    void hardDeleteSession_whenNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sessionService.hardDeleteSession(sessionId, userId))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(sessionRepository).findById(sessionId);
        verify(sessionRepository, never()).delete(any());
    }

    @Test
    @DisplayName("hardDeleteSession_whenWrongUser_throwsUnauthorizedAccessException")
    void hardDeleteSession_whenWrongUser_throwsUnauthorizedAccessException() {
        // Arrange
        String differentUserId = "user456";
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        // Act & Assert
        assertThatThrownBy(() -> sessionService.hardDeleteSession(sessionId, differentUserId))
                .isInstanceOf(UnauthorizedAccessException.class);

        verify(sessionRepository).findById(sessionId);
        verify(sessionRepository, never()).delete(any());
    }
}
