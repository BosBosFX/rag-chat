package com.ragchat.controller;

import com.ragchat.dto.request.ChatRequest;
import com.ragchat.dto.response.ChatResponse;
import com.ragchat.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** REST controller for RAG-enabled chat. */
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "RAG Chat", description = "AI-powered chat with retrieval-augmented generation")
@SecurityRequirement(name = "apiKey")
public class ChatController {

  private final RagService ragService;

  @PostMapping
  @Operation(
      summary = "Send a chat message with RAG",
      description =
          "Process a user message using RAG: retrieves relevant context from knowledge base,"
              + " generates AI response, and stores the conversation")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Message processed successfully",
            content = @Content(schema = @Schema(implementation = ChatResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
        @ApiResponse(
            responseCode = "404",
            description = "Session not found (if sessionId provided)"),
        @ApiResponse(responseCode = "500", description = "Failed to generate response"),
        @ApiResponse(responseCode = "503", description = "AI service unavailable or model loading")
      })
  public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {

    log.info(
        "RAG chat request from user: {}, message: {}", request.getUserId(), request.getMessage());

    ChatResponse response = ragService.processQuery(request);

    log.info(
        "RAG chat response generated: session={}, chunks={}, time={}ms",
        response.getSessionId(),
        response.getRetrievalMetadata().getChunksRetrieved(),
        response.getRetrievalMetadata().getTotalTimeMs());

    return ResponseEntity.ok(response);
  }
}
