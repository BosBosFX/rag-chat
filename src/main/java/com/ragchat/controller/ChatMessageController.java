package com.ragchat.controller;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.response.MessageDTO;
import com.ragchat.service.ChatMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

/** REST controller for chat message management. */
@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/messages")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat Messages", description = "APIs for managing chat messages within sessions")
@SecurityRequirement(name = "apiKey")
public class ChatMessageController {

  private final ChatMessageService messageService;

  @PostMapping
  @Operation(
      summary = "Add a message to a session",
      description = "Create a new message in a chat session")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Message created successfully",
            content = @Content(schema = @Schema(implementation = MessageDTO.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or context size exceeded"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(
            responseCode = "403",
            description = "Not authorized to add message to this session"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
      })
  public ResponseEntity<MessageDTO> createMessage(
      @Parameter(description = "Session ID") @PathVariable UUID sessionId,
      @Parameter(description = "User ID") @RequestParam String userId,
      @Valid @RequestBody CreateMessageRequest request) {

    MessageDTO message = messageService.createMessage(sessionId, userId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(message);
  }

  @GetMapping
  @Operation(
      summary = "Get message history",
      description = "Retrieve all messages in a session with pagination")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Messages retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Session not found"),
        @ApiResponse(responseCode = "403", description = "Not authorized to access this session"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
      })
  public ResponseEntity<Page<MessageDTO>> getMessageHistory(
      @Parameter(description = "Session ID") @PathVariable UUID sessionId,
      @Parameter(description = "User ID") @RequestParam String userId,
      @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "Sort direction (ASC for oldest first, DESC for newest first)")
          @RequestParam(defaultValue = "ASC")
          String sortDir) {

    // Validate and limit page size
    size = Math.min(size, 100);

    Sort.Direction direction =
        sortDir.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
    Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "createdAt"));

    Page<MessageDTO> messages = messageService.getMessageHistory(sessionId, userId, pageable);
    return ResponseEntity.ok(messages);
  }
}
