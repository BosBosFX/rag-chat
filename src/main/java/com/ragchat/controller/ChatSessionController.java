package com.ragchat.controller;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.request.RenameSessionRequest;
import com.ragchat.dto.request.SetFavoriteRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.service.ChatSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for chat session management
 */
@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat Sessions", description = "APIs for managing chat sessions")
@SecurityRequirement(name = "apiKey")
public class ChatSessionController {

    private final ChatSessionService sessionService;

    @PostMapping
    @Operation(summary = "Create a new chat session", description = "Creates a new chat session for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Session created successfully", content = @Content(schema = @Schema(implementation = SessionDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<SessionDTO> createSession(
            @Valid @RequestBody CreateSessionRequest request) {

        SessionDTO session = sessionService.createSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping
    @Operation(summary = "List user sessions", description = "Get all sessions for a user with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessions retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Page<SessionDTO>> listSessions(
            @Parameter(description = "User ID") @RequestParam String userId,
            @Parameter(description = "Filter by favorite status") @RequestParam(required = false) Boolean favorite,
            @Parameter(description = "Search by session name") @RequestParam(required = false) String search,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") String sortDir) {

        // Validate and limit page size
        size = Math.min(size, 100);

        Sort.Direction direction = sortDir.equalsIgnoreCase("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<SessionDTO> sessions = sessionService.getUserSessions(userId, favorite, search, pageable);
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get session by ID", description = "Retrieve a specific session by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found"),
            @ApiResponse(responseCode = "403", description = "Not authorized to access this session"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<SessionDTO> getSession(
            @Parameter(description = "Session ID") @PathVariable UUID id,
            @Parameter(description = "User ID") @RequestParam String userId) {

        SessionDTO session = sessionService.getSessionById(id, userId);
        return ResponseEntity.ok(session);
    }

    @PutMapping("/{id}/rename")
    @Operation(summary = "Rename session", description = "Update the name of a chat session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session renamed successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to modify this session"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<SessionDTO> renameSession(
            @Parameter(description = "Session ID") @PathVariable UUID id,
            @Parameter(description = "User ID") @RequestParam String userId,
            @Valid @RequestBody RenameSessionRequest request) {

        SessionDTO session = sessionService.renameSession(id, userId, request);
        return ResponseEntity.ok(session);
    }

    @PutMapping("/{id}/favorite")
    @Operation(summary = "Set favorite status", description = "Mark or unmark a session as favorite")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Favorite status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Not authorized to modify this session"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<SessionDTO> setFavorite(
            @Parameter(description = "Session ID") @PathVariable UUID id,
            @Parameter(description = "User ID") @RequestParam String userId,
            @Valid @RequestBody SetFavoriteRequest request) {

        SessionDTO session = sessionService.setFavorite(id, userId, request);
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete session", description = "Soft delete a session (can be recovered)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Session soft deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete this session"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Void> softDeleteSession(
            @Parameter(description = "Session ID") @PathVariable UUID id,
            @Parameter(description = "User ID") @RequestParam String userId) {

        sessionService.softDeleteSession(id, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/permanent")
    @Operation(summary = "Hard delete session", description = "Permanently delete a session and all its messages")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Session permanently deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found"),
            @ApiResponse(responseCode = "403", description = "Not authorized to delete this session"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key")
    })
    public ResponseEntity<Void> hardDeleteSession(
            @Parameter(description = "Session ID") @PathVariable UUID id,
            @Parameter(description = "User ID") @RequestParam String userId) {

        sessionService.hardDeleteSession(id, userId);
        return ResponseEntity.noContent().build();
    }
}
