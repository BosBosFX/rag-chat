package com.ragchat.mapper;

import com.ragchat.dto.request.CreateDocumentRequest;
import com.ragchat.dto.response.DocumentDTO;
import com.ragchat.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/** Mapper for Document entity and DTOs. */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentMapper {

    /**
     * Convert Document entity to DTO.
     *
     * @param document the entity.
     * @return the DTO.
     */
    @Mapping(target = "chunkCount", expression = "java(document.getChunkCount())")
    DocumentDTO toDto(Document document);

    /**
     * Convert CreateDocumentRequest to Document entity.
     *
     * @param request the request DTO.
     * @return the entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "chunks", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Document toEntity(CreateDocumentRequest request);
}
