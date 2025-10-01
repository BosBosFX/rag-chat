package com.ragchat.integration;

import com.ragchat.dto.request.CreateSessionRequest;
import com.ragchat.dto.request.RenameSessionRequest;
import com.ragchat.dto.request.SetFavoriteRequest;
import com.ragchat.dto.response.SessionDTO;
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

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("ChatSessionController Integration Tests")
class ChatSessionControllerIntegrationTest {

    @LocalServerPort
    private Integer port;

    @Autowired
    private ChatSessionRepository sessionRepository;

    private static final String API_KEY = "test-api-key-1";
    private static final String BASE_PATH = "/api/v1/sessions";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        sessionRepository.deleteAll();
    }

    @Test
    @DisplayName("createSession_withValidData_returns201")
    void createSession_withValidData_returns201() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Integration Test Session")
                .build();

        given()
                .header("X-API-Key", API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .body("userId", equalTo("user123"))
                .body("sessionName", equalTo("Integration Test Session"))
                .body("isFavorite", equalTo(false))
                .body("messageCount", equalTo(0))
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("createSession_withoutApiKey_returns403")
    void createSession_withoutApiKey_returns403() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(403); // Spring Security returns 403 for unauthenticated
    }

    @Test
    @DisplayName("createSession_withInvalidData_returns400")
    void createSession_withInvalidData_returns400() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("") // Invalid - blank
                .sessionName("Test Session")
                .build();

        given()
                .header("X-API-Key", API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(400)
                .body("error", equalTo("Bad Request"))
                .body("validationErrors", notNullValue());
    }

    @Test
    @DisplayName("listSessions_withPagination_returnsPagedResults")
    void listSessions_withPagination_returnsPagedResults() {
        // Arrange - create 3 sessions
        for (int i = 1; i <= 3; i++) {
            CreateSessionRequest request = CreateSessionRequest.builder()
                    .userId("user123")
                    .sessionName("Session " + i)
                    .build();

            given()
                    .header("X-API-Key", API_KEY)
                    .contentType(ContentType.JSON)
                    .body(request)
                    .when()
                    .post(BASE_PATH);
        }

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("content.size()", equalTo(2))
                .body("totalElements", equalTo(3))
                .body("totalPages", equalTo(2));
    }

    @Test
    @DisplayName("getSessionById_withValidId_returns200")
    void getSessionById_withValidId_returns200() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Test Session");

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .when()
                .get(BASE_PATH + "/{id}", created.getId())
                .then()
                .statusCode(200)
                .body("id", equalTo(created.getId().toString()))
                .body("sessionName", equalTo("Test Session"));
    }

    @Test
    @DisplayName("renameSession_withValidData_returns200")
    void renameSession_withValidData_returns200() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Original Name");
        RenameSessionRequest request = RenameSessionRequest.builder()
                .sessionName("New Name")
                .build();

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put(BASE_PATH + "/{id}/rename", created.getId())
                .then()
                .statusCode(200)
                .body("sessionName", equalTo("New Name"));
    }

    @Test
    @DisplayName("setFavorite_withValidData_returns200")
    void setFavorite_withValidData_returns200() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Test Session");
        SetFavoriteRequest request = SetFavoriteRequest.builder()
                .isFavorite(true)
                .build();

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put(BASE_PATH + "/{id}/favorite", created.getId())
                .then()
                .statusCode(200)
                .body("isFavorite", equalTo(true));
    }

    @Test
    @DisplayName("softDeleteSession_withValidId_returns204")
    void softDeleteSession_withValidId_returns204() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Test Session");

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .when()
                .delete(BASE_PATH + "/{id}", created.getId())
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("hardDeleteSession_withValidId_returns204")
    void hardDeleteSession_withValidId_returns204() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Test Session");

        // Act & Assert
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user123")
                .when()
                .delete(BASE_PATH + "/{id}/permanent", created.getId())
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("getSession_withWrongUser_returns404")
    void getSession_withWrongUser_returns404() {
        // Arrange
        SessionDTO created = createTestSession("user123", "Test Session");

        // Act & Assert - different user trying to access
        given()
                .header("X-API-Key", API_KEY)
                .queryParam("userId", "user456")
                .when()
                .get(BASE_PATH + "/{id}", created.getId())
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"));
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
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .as(SessionDTO.class);
    }
}
