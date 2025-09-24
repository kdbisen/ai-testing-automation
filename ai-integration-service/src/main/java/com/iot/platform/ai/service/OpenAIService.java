package com.iot.platform.ai.service;

import com.iot.platform.ai.model.AIRequest;
import com.iot.platform.ai.model.AIProvider;
import com.iot.platform.ai.model.AIRequestType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

/**
 * OpenAI Integration Service
 * 
 * Provides integration with OpenAI GPT models for text generation,
 * chat, and other AI capabilities in the IoT platform.
 */
@Service
public class OpenAIService {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenAIService.class);
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    private final String openaiApiKey;
    private final String openaiBaseUrl = "https://api.openai.com/v1";
    
    public OpenAIService() {
        this.openaiApiKey = System.getenv("OPENAI_API_KEY");
    }
    
    /**
     * Generate text using OpenAI GPT
     * 
     * @param request the AI request
     * @return generated text response
     */
    public Mono<String> generateText(AIRequest request) {
        logger.info("Generating text with OpenAI for request: {}", request.getRequestId());
        
        return webClientBuilder.build()
                .post()
                .uri(openaiBaseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + openaiApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(createOpenAIRequest(request))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> extractTextFromResponse(response))
                .timeout(Duration.ofSeconds(30))
                .doOnSuccess(response -> logger.info("OpenAI text generation completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("OpenAI text generation failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * Generate streaming text using OpenAI GPT
     * 
     * @param request the AI request
     * @return streaming text response
     */
    public Mono<String> generateStreamingText(AIRequest request) {
        logger.info("Generating streaming text with OpenAI for request: {}", request.getRequestId());
        
        Map<String, Object> openAIRequest = createOpenAIRequest(request);
        openAIRequest.put("stream", true);
        
        return webClientBuilder.build()
                .post()
                .uri(openaiBaseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + openaiApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(openAIRequest)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofMinutes(2))
                .doOnSuccess(response -> logger.info("OpenAI streaming text generation completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("OpenAI streaming text generation failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * Analyze IoT data using OpenAI
     * 
     * @param request the AI request with IoT data context
     * @return analysis response
     */
    public Mono<String> analyzeIoTData(AIRequest request) {
        logger.info("Analyzing IoT data with OpenAI for request: {}", request.getRequestId());
        
        String enhancedPrompt = createIoTDataPrompt(request);
        request.setPrompt(enhancedPrompt);
        
        return generateText(request);
    }
    
    /**
     * Troubleshoot IoT device issues
     * 
     * @param request the AI request with device context
     * @return troubleshooting response
     */
    public Mono<String> troubleshootDevice(AIRequest request) {
        logger.info("Troubleshooting device with OpenAI for request: {}", request.getRequestId());
        
        String enhancedPrompt = createTroubleshootingPrompt(request);
        request.setPrompt(enhancedPrompt);
        
        return generateText(request);
    }
    
    /**
     * Generate code for IoT applications
     * 
     * @param request the AI request with code requirements
     * @return generated code
     */
    public Mono<String> generateCode(AIRequest request) {
        logger.info("Generating code with OpenAI for request: {}", request.getRequestId());
        
        String enhancedPrompt = createCodeGenerationPrompt(request);
        request.setPrompt(enhancedPrompt);
        
        return generateText(request);
    }
    
    /**
     * Create OpenAI API request payload
     * 
     * @param request the AI request
     * @return OpenAI request payload
     */
    private Map<String, Object> createOpenAIRequest(AIRequest request) {
        return Map.of(
            "model", request.getModelName() != null ? request.getModelName() : "gpt-4o",
            "messages", createMessages(request),
            "max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 1000,
            "temperature", request.getTemperature() != null ? request.getTemperature() : 0.7,
            "top_p", request.getTopP() != null ? request.getTopP() : 1.0,
            "frequency_penalty", request.getFrequencyPenalty() != null ? request.getFrequencyPenalty() : 0.0,
            "presence_penalty", request.getPresencePenalty() != null ? request.getPresencePenalty() : 0.0
        );
    }
    
    /**
     * Create messages array for OpenAI request
     * 
     * @param request the AI request
     * @return messages array
     */
    private Object[] createMessages(AIRequest request) {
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
     * Extract text from OpenAI response
     * 
     * @param response the OpenAI response
     * @return extracted text
     */
    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> response) {
        try {
            Map<String, Object> choices = (Map<String, Object>) ((java.util.List<?>) response.get("choices")).get(0);
            Map<String, Object> message = (Map<String, Object>) choices.get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            logger.error("Error extracting text from OpenAI response", e);
            return "Error processing response";
        }
    }
    
    /**
     * Create enhanced prompt for IoT data analysis
     * 
     * @param request the AI request
     * @return enhanced prompt
     */
    private String createIoTDataPrompt(AIRequest request) {
        return String.format("""
            You are an IoT data analyst. Analyze the following IoT data and provide insights:
            
            Context: %s
            
            Data/Query: %s
            
            Please provide:
            1. Key insights from the data
            2. Potential issues or anomalies
            3. Recommendations for optimization
            4. Trends and patterns observed
            """, 
            request.getContext() != null ? request.getContext() : "No additional context",
            request.getPrompt()
        );
    }
    
    /**
     * Create enhanced prompt for device troubleshooting
     * 
     * @param request the AI request
     * @return enhanced prompt
     */
    private String createTroubleshootingPrompt(AIRequest request) {
        return String.format("""
            You are an IoT device troubleshooting expert. Help troubleshoot the following device issue:
            
            Device Context: %s
            
            Issue Description: %s
            
            Please provide:
            1. Possible causes of the issue
            2. Step-by-step troubleshooting guide
            3. Preventive measures
            4. When to contact support
            """, 
            request.getContext() != null ? request.getContext() : "No device context provided",
            request.getPrompt()
        );
    }
    
    /**
     * Create enhanced prompt for code generation
     * 
     * @param request the AI request
     * @return enhanced prompt
     */
    private String createCodeGenerationPrompt(AIRequest request) {
        return String.format("""
            You are an IoT software developer. Generate code based on the following requirements:
            
            Context: %s
            
            Requirements: %s
            
            Please provide:
            1. Clean, well-commented code
            2. Error handling
            3. Best practices for IoT development
            4. Testing recommendations
            """, 
            request.getContext() != null ? request.getContext() : "No additional context",
            request.getPrompt()
        );
    }
}
