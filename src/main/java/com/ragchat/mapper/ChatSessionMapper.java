package com.ragchat.mapper;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.entity.ChatSession;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * MapStruct mapper for ChatSession entity
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class ChatSessionMapper {

    @Autowired
    private com.ragchat.repository.ChatSessionRepository chatSessionRepository;

    /**
     * Convert ChatSession entity to SessionDTO
     */
    @Mapping(target = "messageCount", expression = "java(getMessageCount(entity))")
    public abstract SessionDTO toDTO(ChatSession entity);

    /**
     * Convert CreateSessionRequest to ChatSession entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isFavorite", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "messages", ignore = true)
    public abstract ChatSession toEntity(CreateSessionRequest request);

    /**
     * Convert list of ChatSession entities to list of SessionDTOs
     */
    public abstract List<SessionDTO> toDTOList(List<ChatSession> entities);

    /**
     * Helper method to get message count for a session
     */
    protected Long getMessageCount(ChatSession entity) {
        if (entity == null || entity.getId() == null) {
            return 0L;
        }
        try {
            return chatSessionRepository.countMessagesBySessionId(entity.getId());
        } catch (Exception e) {
            return 0L;
        }
    }
}
