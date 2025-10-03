package com.ragchat.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ragchat.config.HuggingFaceConfig;
import com.ragchat.service.HuggingFaceService;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

/**
 * Implementation of HuggingFaceService for LLM text generation.
 *
 * <p>Uses Hugging Face Inference API to generate responses using Mistral-7B-Instruct model.
 */
@Service
@Slf4j
public class HuggingFaceServiceImpl implements HuggingFaceService {

  private final HuggingFaceConfig config;
  private final OkHttpClient httpClient;
  private final ObjectMapper objectMapper;

  private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

  public HuggingFaceServiceImpl(HuggingFaceConfig config) {
    this.config = config;
    this.objectMapper = new ObjectMapper();
    this.httpClient =
        new OkHttpClient.Builder()
            .connectTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
            .readTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
            .writeTimeout(config.getTimeoutSeconds(), TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build();

    log.info("HuggingFaceService initialized with LLM model: {}", config.getLlmModel());
  }

  @Override
  public String generateResponse(String prompt) {
    return generateResponse(prompt, config.getMaxTokens(), config.getTemperature());
  }

  @Override
  public String generateResponse(String prompt, int maxTokens, double temperature) {
    if (prompt == null || prompt.trim().isEmpty()) {
      log.warn("Attempted to generate response with null or empty prompt");
      return "";
    }

    try {
      // Build request body with parameters
      Map<String, Object> requestBody = new HashMap<>();
      requestBody.put("inputs", prompt);

      Map<String, Object> parameters = new HashMap<>();
      parameters.put("max_new_tokens", maxTokens);
      parameters.put("temperature", temperature);
      parameters.put("return_full_text", false);
      requestBody.put("parameters", parameters);

      String requestJson = objectMapper.writeValueAsString(requestBody);

      Request request =
          new Request.Builder()
              .url(config.getLlmModelUrl())
              .addHeader("Authorization", "Bearer " + config.getApiKey())
              .addHeader("Content-Type", "application/json")
              .post(RequestBody.create(requestJson, JSON))
              .build();

      // Execute request
      try (Response response = httpClient.newCall(request).execute()) {
        if (!response.isSuccessful()) {
          String errorBody = response.body() != null ? response.body().string() : "No error body";
          log.error(
              "Hugging Face LLM API error: {} - {} - {}",
              response.code(),
              response.message(),
              errorBody);

          // Check if model is loading
          if (response.code() == 503 && errorBody.contains("loading")) {
            return "The AI model is currently loading. Please try again in a moment.";
          }

          // Fallback for 404 (free tier limitations)
          if (response.code() == 404) {
            log.warn(
                "HuggingFace model not available (404). Using fallback response. Consider using"
                    + " paid tier or dedicated inference endpoint.");
            // Return a response that shows the RAG context was retrieved
            return "Based on the provided context: "
                + prompt.substring(0, Math.min(200, prompt.length()))
                + "... [AI model unavailable on free tier - this is a demonstration response"
                + " showing RAG retrieval works. For full AI responses, use a paid HuggingFace tier"
                + " or local LLM]";
          }

          throw new RuntimeException(
              "Failed to generate response: " + response.code() + " " + response.message());
        }

        String responseBody = response.body().string();
        return parseLlmResponse(responseBody);
      }

    } catch (IOException e) {
      log.error("Error calling Hugging Face LLM API", e);
      throw new RuntimeException("Failed to generate response: " + e.getMessage(), e);
    }
  }

  @Override
  public boolean isAvailable() {
    try {
      // Try to generate a short response
      String response = generateResponse("Test", 10, 0.7);
      return response != null && !response.isEmpty();
    } catch (Exception e) {
      log.warn("HuggingFace LLM service is not available: {}", e.getMessage());
      return false;
    }
  }

  /**
   * Parse the LLM response from Hugging Face API.
   *
   * @param responseBody the JSON response.
   * @return generated text.
   * @throws IOException if parsing fails.
   */
  private String parseLlmResponse(String responseBody) throws IOException {
    JsonNode root = objectMapper.readTree(responseBody);

    // Response format: [{"generated_text": "..."}] or {"generated_text": "..."}
    if (root.isArray() && root.size() > 0) {
      JsonNode firstResult = root.get(0);
      if (firstResult.has("generated_text")) {
        return firstResult.get("generated_text").asText();
      }
    } else if (root.has("generated_text")) {
      return root.get("generated_text").asText();
    }

    // Fallback: return raw response if unexpected format
    log.warn("Unexpected LLM response format, returning raw text");
    return responseBody;
  }
}
