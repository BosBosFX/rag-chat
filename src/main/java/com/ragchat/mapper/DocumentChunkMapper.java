package com.ragchat.mapper;

import com.ragchat.dto.response.DocumentChunkDTO;
import com.ragchat.entity.DocumentChunk;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/** Mapper for DocumentChunk entity and DTOs. */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentChunkMapper {

    /**
     * Convert DocumentChunk entity to DTO.
     *
     * @param chunk the entity.
     * @return the DTO.
     */
    @Mapping(target = "documentId", source = "document.id")
    @Mapping(target = "hasEmbedding", expression = "java(chunk.hasEmbedding())")
    DocumentChunkDTO toDto(DocumentChunk chunk);
}
