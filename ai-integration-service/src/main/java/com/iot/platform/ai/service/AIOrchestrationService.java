package com.iot.platform.ai.service;

import com.iot.platform.ai.model.AIRequest;
import com.iot.platform.ai.model.AIProvider;
import com.iot.platform.ai.model.AIRequestType;
import com.iot.platform.ai.model.AIRequestStatus;
import com.iot.platform.ai.repository.AIRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * AI Orchestration Service
 * 
 * Orchestrates AI requests across different providers and manages
 * the AI request lifecycle in the IoT platform.
 */
@Service
public class AIOrchestrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AIOrchestrationService.class);
    
    @Autowired
    private AIRequestRepository aiRequestRepository;
    
    @Autowired
    private OpenAIService openAIService;
    
    @Autowired
    private OllamaService ollamaService;
    
    @Autowired
    private MCPService mcpService;
    
    /**
     * Process AI request
     * 
     * @param request the AI request
     * @return processed response
     */
    public Mono<String> processAIRequest(AIRequest request) {
        logger.info("Processing AI request: {} with provider: {}", request.getRequestId(), request.getAiProvider());
        
        // Save request to database
        aiRequestRepository.save(request);
        
        // Mark as processing
        request.markAsProcessing();
        aiRequestRepository.save(request);
        
        long startTime = System.currentTimeMillis();
        
        return processWithProvider(request)
                .doOnSuccess(response -> {
                    long latency = System.currentTimeMillis() - startTime;
                    request.markAsCompleted(response, estimateTokens(response), calculateCost(request, response), latency);
                    aiRequestRepository.save(request);
                    logger.info("AI request completed successfully: {}", request.getRequestId());
                })
                .doOnError(error -> {
                    long latency = System.currentTimeMillis() - startTime;
                    request.markAsFailed(error.getMessage());
                    aiRequestRepository.save(request);
                    logger.error("AI request failed: {}", request.getRequestId(), error);
                });
    }
    
    /**
     * Process request with specific provider
     * 
     * @param request the AI request
     * @return processed response
     */
    private Mono<String> processWithProvider(AIRequest request) {
        switch (request.getAiProvider()) {
            case OPENAI:
                return processWithOpenAI(request);
            case OLLAMA:
                return processWithOllama(request);
            case MCP_SERVER:
                return processWithMCP(request);
            case AZURE_OPENAI:
                return processWithAzureOpenAI(request);
            case AWS_BEDROCK:
                return processWithAWSBedrock(request);
            case GOOGLE_AI:
                return processWithGoogleAI(request);
            case ANTHROPIC:
                return processWithAnthropic(request);
            case HUGGING_FACE:
                return processWithHuggingFace(request);
            case LOCAL_LLM:
                return processWithLocalLLM(request);
            default:
                return Mono.error(new IllegalArgumentException("Unsupported AI provider: " + request.getAiProvider()));
        }
    }
    
    /**
     * Process with OpenAI
     */
    private Mono<String> processWithOpenAI(AIRequest request) {
        if (request.getRequestType().supportsStreaming()) {
            return openAIService.generateStreamingText(request);
        } else {
            return openAIService.generateText(request);
        }
    }
    
    /**
     * Process with Ollama
     */
    private Mono<String> processWithOllama(AIRequest request) {
        if (request.getRequestType().supportsStreaming()) {
            return ollamaService.generateStreamingText(request);
        } else {
            return ollamaService.generateText(request);
        }
    }
    
    /**
     * Process with MCP Server
     */
    private Mono<String> processWithMCP(AIRequest request) {
        return mcpService.processRequest(request);
    }
    
    /**
     * Process with Azure OpenAI (placeholder)
     */
    private Mono<String> processWithAzureOpenAI(AIRequest request) {
        // Implementation for Azure OpenAI
        return Mono.just("Azure OpenAI integration coming soon");
    }
    
    /**
     * Process with AWS Bedrock (placeholder)
     */
    private Mono<String> processWithAWSBedrock(AIRequest request) {
        // Implementation for AWS Bedrock
        return Mono.just("AWS Bedrock integration coming soon");
    }
    
    /**
     * Process with Google AI (placeholder)
     */
    private Mono<String> processWithGoogleAI(AIRequest request) {
        // Implementation for Google AI
        return Mono.just("Google AI integration coming soon");
    }
    
    /**
     * Process with Anthropic (placeholder)
     */
    private Mono<String> processWithAnthropic(AIRequest request) {
        // Implementation for Anthropic
        return Mono.just("Anthropic integration coming soon");
    }
    
    /**
     * Process with Hugging Face (placeholder)
     */
    private Mono<String> processWithHuggingFace(AIRequest request) {
        // Implementation for Hugging Face
        return Mono.just("Hugging Face integration coming soon");
    }
    
    /**
     * Process with Local LLM (placeholder)
     */
    private Mono<String> processWithLocalLLM(AIRequest request) {
        // Implementation for Local LLM
        return Mono.just("Local LLM integration coming soon");
    }
    
    /**
     * Create AI request with default values
     * 
     * @param userId the user ID
     * @param prompt the prompt
     * @param provider the AI provider
     * @param requestType the request type
     * @return AI request
     */
    public AIRequest createAIRequest(String userId, String prompt, AIProvider provider, AIRequestType requestType) {
        String requestId = UUID.randomUUID().toString();
        AIRequest request = new AIRequest(requestId, userId, prompt, provider, requestType);
        
        // Set default model based on provider
        request.setModelName(provider.getDefaultModel());
        
        // Set default parameters based on request type
        if (requestType.requiresIoTContext()) {
            request.setContext("You are an IoT platform AI assistant. Provide helpful responses about IoT devices, data analysis, and platform management.");
        }
        
        return request;
    }
    
    /**
     * Estimate tokens in response
     * 
     * @param response the response text
     * @return estimated token count
     */
    private Integer estimateTokens(String response) {
        // Simple estimation: ~4 characters per token
        return response.length() / 4;
    }
    
    /**
     * Calculate cost based on provider and usage
     * 
     * @param request the AI request
     * @param response the response
     * @return calculated cost
     */
    private Double calculateCost(AIRequest request, String response) {
        // Cost calculation based on provider
        switch (request.getAiProvider()) {
            case OPENAI:
                return calculateOpenAICost(request, response);
            case OLLAMA:
                return 0.0; // Free local model
            case MCP_SERVER:
                return 0.0; // Free local server
            default:
                return 0.0;
        }
    }
    
    /**
     * Calculate OpenAI cost
     * 
     * @param request the AI request
     * @param response the response
     * @return OpenAI cost
     */
    private Double calculateOpenAICost(AIRequest request, String response) {
        // Simplified cost calculation
        // GPT-4: ~$0.03 per 1K tokens
        int totalTokens = estimateTokens(request.getPrompt()) + estimateTokens(response);
        return (totalTokens / 1000.0) * 0.03;
    }
}
