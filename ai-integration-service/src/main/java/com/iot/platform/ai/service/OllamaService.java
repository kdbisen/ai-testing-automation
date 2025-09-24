package com.iot.platform.ai.service;

import com.iot.platform.ai.model.AIRequest;
import com.iot.platform.ai.model.AIProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * Ollama Integration Service
 * 
 * Provides integration with Ollama for running open-source LLMs
 * locally in the IoT platform.
 */
@Service
public class OllamaService {
    
    private static final Logger logger = LoggerFactory.getLogger(OllamaService.class);
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    private final String ollamaBaseUrl;
    
    public OllamaService() {
        this.ollamaBaseUrl = System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434");
    }
    
    /**
     * Generate text using Ollama
     * 
     * @param request the AI request
     * @return generated text response
     */
    public Mono<String> generateText(AIRequest request) {
        logger.info("Generating text with Ollama for request: {}", request.getRequestId());
        
        return webClientBuilder.build()
                .post()
                .uri(ollamaBaseUrl + "/api/generate")
                .header("Content-Type", "application/json")
                .bodyValue(createOllamaRequest(request))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> extractTextFromResponse(response))
                .timeout(Duration.ofMinutes(5))
                .doOnSuccess(response -> logger.info("Ollama text generation completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("Ollama text generation failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * Generate streaming text using Ollama
     * 
     * @param request the AI request
     * @return streaming text response
     */
    public Mono<String> generateStreamingText(AIRequest request) {
        logger.info("Generating streaming text with Ollama for request: {}", request.getRequestId());
        
        Map<String, Object> ollamaRequest = createOllamaRequest(request);
        ollamaRequest.put("stream", true);
        
        return webClientBuilder.build()
                .post()
                .uri(ollamaBaseUrl + "/api/generate")
                .header("Content-Type", "application/json")
                .bodyValue(ollamaRequest)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMinutes(10))
                .doOnSuccess(response -> logger.info("Ollama streaming text generation completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("Ollama streaming text generation failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * Chat with Ollama model
     * 
     * @param request the AI request
     * @return chat response
     */
    public Mono<String> chat(AIRequest request) {
        logger.info("Chatting with Ollama for request: {}", request.getRequestId());
        
        return webClientBuilder.build()
                .post()
                .uri(ollamaBaseUrl + "/api/chat")
                .header("Content-Type", "application/json")
                .bodyValue(createOllamaChatRequest(request))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> extractTextFromResponse(response))
                .timeout(Duration.ofMinutes(5))
                .doOnSuccess(response -> logger.info("Ollama chat completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("Ollama chat failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * List available Ollama models
     * 
     * @return list of available models
     */
    public Mono<Map<String, Object>> listModels() {
        logger.info("Listing Ollama models");
        
        return webClientBuilder.build()
                .get()
                .uri(ollamaBaseUrl + "/api/tags")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(30))
                .doOnSuccess(response -> logger.info("Ollama models listed successfully"))
                .doOnError(error -> logger.error("Failed to list Ollama models", error));
    }
    
    /**
     * Pull a new model to Ollama
     * 
     * @param modelName the model name to pull
     * @return pull status
     */
    public Mono<String> pullModel(String modelName) {
        logger.info("Pulling Ollama model: {}", modelName);
        
        return webClientBuilder.build()
                .post()
                .uri(ollamaBaseUrl + "/api/pull")
                .header("Content-Type", "application/json")
                .bodyValue(Map.of("name", modelName))
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMinutes(30))
                .doOnSuccess(response -> logger.info("Ollama model {} pulled successfully", modelName))
                .doOnError(error -> logger.error("Failed to pull Ollama model: {}", modelName, error));
    }
    
    /**
     * Create Ollama API request payload
     * 
     * @param request the AI request
     * @return Ollama request payload
     */
    private Map<String, Object> createOllamaRequest(AIRequest request) {
        return Map.of(
            "model", request.getModelName() != null ? request.getModelName() : "llama3.1",
            "prompt", request.getPrompt(),
            "stream", false,
            "options", Map.of(
                "temperature", request.getTemperature() != null ? request.getTemperature() : 0.7,
                "top_p", request.getTopP() != null ? request.getTopP() : 1.0,
                "num_predict", request.getMaxTokens() != null ? request.getMaxTokens() : 1000
            )
        );
    }
    
    /**
     * Create Ollama chat request payload
     * 
     * @param request the AI request
     * @return Ollama chat request payload
     */
    private Map<String, Object> createOllamaChatRequest(AIRequest request) {
        return Map.of(
            "model", request.getModelName() != null ? request.getModelName() : "llama3.1",
            "messages", createOllamaMessages(request),
            "stream", false,
            "options", Map.of(
                "temperature", request.getTemperature() != null ? request.getTemperature() : 0.7,
                "top_p", request.getTopP() != null ? request.getTopP() : 1.0,
                "num_predict", request.getMaxTokens() != null ? request.getMaxTokens() : 1000
            )
        );
    }
    
    /**
     * Create messages array for Ollama chat request
     * 
     * @param request the AI request
     * @return messages array
     */
    private Object[] createOllamaMessages(AIRequest request) {
        if (request.getContext() != null && !request.getContext().isEmpty()) {
            return new Object[]{
                Map.of("role", "system", "content", request.getContext()),
                Map.of("role", "user", "content", request.getPrompt())
            };
        } else {
            return new Object[]{
                Map.of("role", "user", "content", request.getPrompt())
            };
        }
    }
    
    /**
     * Extract text from Ollama response
     * 
     * @param response the Ollama response
     * @return extracted text
     */
    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> response) {
        try {
            return (String) response.get("response");
        } catch (Exception e) {
            logger.error("Error extracting text from Ollama response", e);
            return "Error processing response";
        }
    }
}
