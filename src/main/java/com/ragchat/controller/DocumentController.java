package com.ragchat.controller;

import com.ragchat.dto.request.CreateDocumentRequest;
import com.ragchat.dto.response.DocumentChunkDTO;
import com.ragchat.dto.response.DocumentDTO;
import com.ragchat.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** REST controller for document management in the knowledge base. */
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Documents", description = "APIs for managing knowledge base documents")
@SecurityRequirement(name = "apiKey")
public class DocumentController {

  private final DocumentService documentService;

  @PostMapping
  @Operation(
      summary = "Upload a document to the knowledge base",
      description =
          "Uploads a document, chunks it, generates embeddings, and stores in the knowledge base for"
              + " RAG")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Document uploaded and processed successfully",
            content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(
            responseCode = "500",
            description = "Failed to process document or generate embeddings")
      })
  public ResponseEntity<DocumentDTO> uploadDocument(
      @Valid @RequestBody CreateDocumentRequest request,
      @Parameter(description = "User ID uploading the document") @RequestParam String userId) {

    log.info("Upload document request: {} (user: {})", request.getTitle(), userId);

    DocumentDTO document = documentService.uploadDocument(request, userId);

    return ResponseEntity.status(HttpStatus.CREATED).body(document);
  }

  @GetMapping
  @Operation(
      summary = "List all documents",
      description = "Get paginated list of documents in the knowledge base")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
      })
  public ResponseEntity<Page<DocumentDTO>> listDocuments(
      @Parameter(description = "User ID to filter by (null for all)")
          @RequestParam(required = false)
          String userId,
      @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0")
          int page,
      @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt")
          String sortBy,
      @Parameter(description = "Sort direction (ASC/DESC)") @RequestParam(defaultValue = "DESC")
          String sortDir) {

    Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);

    Page<DocumentDTO> documents = documentService.listDocuments(userId, pageable);

    return ResponseEntity.ok(documents);
  }

  @GetMapping("/{documentId}")
  @Operation(summary = "Get document by ID", description = "Retrieve a specific document details")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Document retrieved successfully",
            content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(responseCode = "404", description = "Document not found")
      })
  public ResponseEntity<DocumentDTO> getDocument(
      @Parameter(description = "Document ID") @PathVariable UUID documentId,
      @Parameter(description = "User ID for access control") @RequestParam String userId) {

    DocumentDTO document = documentService.getDocument(documentId, userId);

    return ResponseEntity.ok(document);
  }

  @GetMapping("/search")
  @Operation(
      summary = "Search documents",
      description = "Search documents by title or content with pagination")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
      })
  public ResponseEntity<Page<DocumentDTO>> searchDocuments(
      @Parameter(description = "Search query") @RequestParam String query,
      @Parameter(description = "User ID to filter by") @RequestParam(required = false)
          String userId,
      @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

    Pageable pageable = PageRequest.of(page, size);
    Page<DocumentDTO> documents = documentService.searchDocuments(query, userId, pageable);

    return ResponseEntity.ok(documents);
  }

  @DeleteMapping("/{documentId}")
  @Operation(
      summary = "Delete a document",
      description = "Soft delete a document from the knowledge base")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(responseCode = "404", description = "Document not found")
      })
  public ResponseEntity<Void> deleteDocument(
      @Parameter(description = "Document ID") @PathVariable UUID documentId,
      @Parameter(description = "User ID for access control") @RequestParam String userId) {

    documentService.deleteDocument(documentId, userId);

    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{documentId}/reprocess")
  @Operation(
      summary = "Reprocess a document",
      description = "Re-chunk and re-embed a document (useful after config changes)")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Document reprocessed successfully",
            content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(responseCode = "404", description = "Document not found")
      })
  public ResponseEntity<DocumentDTO> reprocessDocument(
      @Parameter(description = "Document ID") @PathVariable UUID documentId,
      @Parameter(description = "User ID for access control") @RequestParam String userId) {

    DocumentDTO document = documentService.reprocessDocument(documentId, userId);

    return ResponseEntity.ok(document);
  }

  @GetMapping("/{documentId}/chunks")
  @Operation(
      summary = "Get document chunks",
      description = "Retrieve all chunks for a specific document")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Chunks retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(responseCode = "404", description = "Document not found")
      })
  public ResponseEntity<List<DocumentChunkDTO>> getDocumentChunks(
      @Parameter(description = "Document ID") @PathVariable UUID documentId) {

    List<DocumentChunkDTO> chunks = documentService.getDocumentChunks(documentId);

    return ResponseEntity.ok(chunks);
  }

  @GetMapping("/stats")
  @Operation(
      summary = "Get document statistics",
      description = "Get statistics about documents in the knowledge base")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
      })
  public ResponseEntity<DocumentStats> getDocumentStats(
      @Parameter(description = "User ID to filter by") @RequestParam(required = false)
          String userId) {

    long totalDocuments =
        userId != null
            ? documentService.countUserDocuments(userId)
            : documentService.countActiveDocuments();

    DocumentStats stats = new DocumentStats(totalDocuments);

    return ResponseEntity.ok(stats);
  }

  /** DTO for document statistics. */
  public record DocumentStats(long totalDocuments) {}
}
