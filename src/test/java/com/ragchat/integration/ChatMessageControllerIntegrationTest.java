package com.ragchat.integration;

import com.ragchat.dto.request.CreateMessageRequest;
import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.response.SessionDTO;
import com.ragchat.entity.MessageSender;
import com.ragchat.repository.ChatMessageRepository;
import com.ragchat.repository.ChatSessionRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("ChatMessageController Integration Tests")
class ChatMessageControllerIntegrationTest {

    @LocalServerPort
    private Integer port;

    @Autowired
    private ChatSessionRepository sessionRepository;

    @Autowired
    private ChatMessageRepository messageRepository;

    private static final String API_KEY = "test-api-key-1";
    private static final String SESSION_BASE_PATH = "/api/v1/sessions";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        messageRepository.deleteAll();
        sessionRepository.deleteAll();
    }

    @Test
    @DisplayName("createMessage_withValidData_returns201")
    void createMessage_withValidData_returns201() {
        // Arrange
        SessionDTO session = createTestSession("user123", "Test Session");

        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content("Hello, world!")
                .build();

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(SESSION_BASE_PATH + "/{sessionId}/messages", session.getId())
                .then()
                .statusCode(201)
                .body("sessionId", equalTo(session.getId().toString()))
                .body("sender", equalTo("USER"))
                .body("content", equalTo("Hello, world!"))
                .body("id", notNullValue())
                .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("createMessage_withContext_savesJSONB")
    void createMessage_withContext_savesJSONB() {
        // Arrange
        SessionDTO session = createTestSession("user123", "Test Session");

        Map<String, Object> context = new HashMap<>();
        context.put("source", "api");
        context.put("confidence", 0.95);

        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.ASSISTANT)
                .content("AI response")
                .retrievedContext(context)
                .build();

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(SESSION_BASE_PATH + "/{sessionId}/messages", session.getId())
                .then()
                .statusCode(201)
                .body("retrievedContext.source", equalTo("api"))
                .body("retrievedContext.confidence", equalTo(0.95f));
    }

    @Test
    @DisplayName("getMessageHistory_withPagination_returnsMessages")
    void getMessageHistory_withPagination_returnsMessages() {
        // Arrange
        SessionDTO session = createTestSession("user123", "Test Session");

        // Create 3 messages
        for (int i = 1; i <= 3; i++) {
            CreateMessageRequest request = CreateMessageRequest.builder()
                    .sender(i % 2 == 0 ? MessageSender.ASSISTANT : MessageSender.USER)
                    .content("Message " + i)
                    .build();

            given()
                    .header("X-API-Key", API_KEY)
                    .queryParam("userId", "user123")
                    .contentType(ContentType.JSON)
                    .body(request)
                    .when()
                    .post(SESSION_BASE_PATH + "/{sessionId}/messages", session.getId());
        }

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get(SESSION_BASE_PATH + "/{sessionId}/messages", session.getId())
                .then()
                .statusCode(200)
                .body("content.size()", equalTo(2))
                .body("totalElements", equalTo(3));
    }

    @Test
    @DisplayName("createMessage_forNonExistentSession_returns404")
    void createMessage_forNonExistentSession_returns404() {
        // Arrange
        CreateMessageRequest request = CreateMessageRequest.builder()
                .sender(MessageSender.USER)
                .content("Hello!")
                .build();

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(SESSION_BASE_PATH + "/{sessionId}/messages", java.util.UUID.randomUUID())
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"));
    }

    @Test
    @DisplayName("getMessageHistory_forDifferentUser_returns404")
    void getMessageHistory_forDifferentUser_returns404() {
        // Arrange
        SessionDTO session = createTestSession("user123", "Test Session");

        // Act & Assert - different user trying to access
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user456")
                .when()
                .get(SESSION_BASE_PATH + "/{sessionId}/messages", session.getId())
                .then()
                .statusCode(404);
    }

    private SessionDTO createTestSession(String userId, String sessionName) {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId(userId)
                .sessionName(sessionName)
                .build();

        return given()
                .header("X-API-Key", API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(SESSION_BASE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .as(SessionDTO.class);
    }
}
