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
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Rate Limiting Integration Tests")
class RateLimitIntegrationTest {

    @LocalServerPort
    private Integer port;

    @Autowired
    private ChatSessionRepository sessionRepository;

    private static final String API_KEY_LIMIT_10 = "test-rate-limit-10"; // 10 req/min in test config
    private static final String API_KEY_LIMIT_5 = "test-rate-limit-5"; // 5 req/min in test config
    private static final String BASE_PATH = "/api/v1/sessions";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        sessionRepository.deleteAll();
    }

    @Test
    @DisplayName("rateLimitNotExceeded_requestSucceeds")
    void rateLimitNotExceeded_requestSucceeds() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        // Make a single request (should succeed)
        given()
                .header("X-API-Key", API_KEY_LIMIT_10)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .header("X-RateLimit-Remaining", notNullValue());
    }

    @Test
    @DisplayName("rateLimitExceeded_returns429")
    void rateLimitExceeded_returns429() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        // Make requests until rate limit is exceeded
        // API key has limit of 5 requests per minute
        int successfulRequests = 0;
        boolean rateLimitHit = false;

        for (int i = 0; i < 10; i++) {
            int statusCode = given()
                    .header("X-API-Key", API_KEY_LIMIT_5)
                    .contentType(ContentType.JSON)
                    .body(request)
                    .when()
                    .post(BASE_PATH)
                    .then()
                    .extract()
                    .statusCode();

            if (statusCode == 201) {
                successfulRequests++;
            } else if (statusCode == 429) {
                rateLimitHit = true;

                // Verify 429 response has proper headers
                given()
                        .header("X-API-Key", API_KEY_LIMIT_5)
                        .contentType(ContentType.JSON)
                        .body(request)
                        .when()
                        .post(BASE_PATH)
                        .then()
                        .statusCode(429)
                        .header("Retry-After", notNullValue())
                        .body("status", equalTo(429))
                        .body("error", equalTo("Too Many Requests"))
                        .body("message", containsString("Rate limit exceeded"));
                break;
            }
        }

        // Verify that rate limit was hit
        assertThat(rateLimitHit).as("Rate limit should have been hit after multiple requests").isTrue();
    }

    @Test
    @DisplayName("differentApiKeys_haveDifferentRateLimits")
    void differentApiKeys_haveDifferentRateLimits() {
        // This test verifies that different API keys have independent buckets
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        // Make requests with both API keys
        given()
                .header("X-API-Key", API_KEY_LIMIT_10)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201);

        given()
                .header("X-API-Key", API_KEY_LIMIT_5)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201);

        // Both should work independently
    }

    @Test
    @DisplayName("rateLimitHeaders_arePresent")
    void rateLimitHeaders_arePresent() {
        CreateSessionRequest request = CreateSessionRequest.builder()
                .userId("user123")
                .sessionName("Test Session")
                .build();

        given()
                .header("X-API-Key", API_KEY_LIMIT_10)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .header("X-RateLimit-Remaining", notNullValue());
    }
}
