package com.ragchat.mapper;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.entity.ChatSession;
import com.ragchat.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = { ChatSessionMapperImpl.class })
@DisplayName("ChatSessionMapper Unit Tests")
class ChatSessionMapperTest {

    @Autowired
    private ChatSessionMapper mapper;

    @MockBean
    private ChatSessionRepository sessionRepository;

    private ChatSession session;
    private CreateSessionRequest request;

    @BeforeEach
    void setUp() {
        session = ChatSession.builder()
                .id(UUID.randomUUID())
                .userId("user123")
                .sessionName("Test Session")
                .isFavorite(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();
    }

    @Test
    @DisplayName("toDTO_withValidEntity_convertsSuccessfully")
    void toDTO_withValidEntity_convertsSuccessfully() {
        // Arrange
        when(sessionRepository.countMessagesBySessionId(any())).thenReturn(5L);

        // Act
        SessionDTO dto = mapper.toDTO(session);

        // Assert
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(session.getId());
        assertThat(dto.getUserId()).isEqualTo(session.getUserId());
        assertThat(dto.getSessionName()).isEqualTo(session.getSessionName());
        assertThat(dto.getIsFavorite()).isEqualTo(session.getIsFavorite());
        assertThat(dto.getCreatedAt()).isEqualTo(session.getCreatedAt());
        assertThat(dto.getUpdatedAt()).isEqualTo(session.getUpdatedAt());
    }

    @Test
    @DisplayName("toEntity_withValidRequest_convertsSuccessfully")
    void toEntity_withValidRequest_convertsSuccessfully() {
        // Act
        ChatSession entity = mapper.toEntity(request);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getUserId()).isEqualTo(request.getUserId());
        assertThat(entity.getSessionName()).isEqualTo(request.getSessionName());
        assertThat(entity.getIsFavorite()).isFalse();
        assertThat(entity.getId()).isNull(); // Not set by mapper
    }

    @Test
    @DisplayName("toDTOList_withValidList_convertsSuccessfully")
    void toDTOList_withValidList_convertsSuccessfully() {
        // Arrange
        ChatSession session2 = ChatSession.builder()
                .id(UUID.randomUUID())
                .userId("user123")
                .sessionName("Session 2")
                .isFavorite(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(sessionRepository.countMessagesBySessionId(any())).thenReturn(0L);

        // Act
        List<SessionDTO> dtos = mapper.toDTOList(List.of(session, session2));

        // Assert
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getSessionName()).isEqualTo("Test Session");
        assertThat(dtos.get(1).getSessionName()).isEqualTo("Session 2");
    }

    @Test
    @DisplayName("toDTO_withNullEntity_returnsNull")
    void toDTO_withNullEntity_returnsNull() {
        // Act
        SessionDTO dto = mapper.toDTO(null);

        // Assert
        assertThat(dto).isNull();
    }
}
