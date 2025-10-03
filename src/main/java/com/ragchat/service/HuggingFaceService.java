package com.ragchat.service;

/**
 * Service for interacting with Hugging Face LLM models.
 *
 * <p>
 * Handles text generation using Hugging Face Inference API.
 */
public interface HuggingFaceService {

    /**
     * Generate text response from LLM.
     *
     * @param prompt the complete prompt including context and question.
     * @return generated text response.
     */
    String generateResponse(String prompt);

    /**
     * Generate response with custom parameters.
     *
     * @param prompt      the prompt.
     * @param maxTokens   maximum tokens to generate.
     * @param temperature temperature for generation (0.0-2.0).
     * @return generated text response.
     */
    String generateResponse(String prompt, int maxTokens, double temperature);

    /**
     * Check if LLM service is available.
     *
     * @return true if API is accessible, false otherwise.
     */
    boolean isAvailable();
}
