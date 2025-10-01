package com.ragchat.integration;

import com.ragchat.dto.request.CreateSessionRequest;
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
@DisplayName("Security Integration Tests")
class SecurityIntegrationTest {

    @LocalServerPort
    private Integer port;

    @Autowired
    private ChatSessionRepository sessionRepository;

    private static final String VALID_API_KEY = "test-api-key-1";
    private static final String INVALID_API_KEY = "invalid-key";
    private static final String BASE_PATH = "/api/v1/sessions";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        sessionRepository.deleteAll();
    }

    @Test
    @DisplayName("requestWithValidApiKey_succeeds")
    void requestWithValidApiKey_succeeds() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        given()
                .header("X-API-Key", VALID_API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201);
    }

    @Test
    @DisplayName("requestWithInvalidApiKey_returns403")
    void requestWithInvalidApiKey_returns403() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        given()
                .header("X-API-Key", INVALID_API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(403); // Invalid API key returns 403
    }

    @Test
    @DisplayName("requestWithoutApiKey_returns403")
    void requestWithoutApiKey_returns403() {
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
    @DisplayName("multipleApiKeys_allWork")
    void multipleApiKeys_allWork() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        // Test with first API key
        given()
                .header("X-API-Key", "test-api-key-1")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201);

        // Test with second API key
        given()
                .header("X-API-Key", "test-api-key-2")
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201);
    }

    @Test
    @DisplayName("healthEndpoint_isPublic")
    void healthEndpoint_isPublic() {
        given()
                // No API key
                .when()
                .get("/actuator/health")
                .then()
                .statusCode(anyOf(equalTo(200), equalTo(503))) // 503 if Redis is down
                .body("status", notNullValue());
    }

    @Test
    @DisplayName("swaggerEndpoint_isPublic")
    void swaggerEndpoint_isPublic() {
        given()
                // No API key
                .when()
                .get("/v3/api-docs")
                .then()
                .statusCode(200)
                .body("openapi", notNullValue());
    }

    @Test
    @DisplayName("traceIdHeader_isAddedToResponse")
    void traceIdHeader_isAddedToResponse() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        given()
                .header("X-API-Key", VALID_API_KEY)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .header("X-Trace-Id", notNullValue());
    }
}
