package com.ragchat.mapper;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.entity.ChatMessage;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for ChatMessage entity
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ChatMessageMapper {

    /**
     * Convert ChatMessage entity to MessageDTO
     */
    @Mapping(target = "sessionId", source = "session.id")
    MessageDTO toDTO(ChatMessage entity);

    /**
     * Convert CreateMessageRequest to ChatMessage entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "session", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ChatMessage toEntity(CreateMessageRequest request);

    /**
     * Convert list of ChatMessage entities to list of MessageDTOs
     */
    List<MessageDTO> toDTOList(List<ChatMessage> entities);
}
