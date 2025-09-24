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
 * MCP (Model Context Protocol) Server Integration Service
 * 
 * Provides integration with MCP servers for enhanced AI capabilities
 * and context-aware processing in the IoT platform.
 */
@Service
public class MCPService {
    
    private static final Logger logger = LoggerFactory.getLogger(MCPService.class);
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    private final String mcpBaseUrl;
    
    public MCPService() {
        this.mcpBaseUrl = System.getenv().getOrDefault("MCP_BASE_URL", "http://localhost:3000");
    }
    
    /**
     * Process request through MCP server
     * 
     * @param request the AI request
     * @return processed response
     */
    public Mono<String> processRequest(AIRequest request) {
        logger.info("Processing request through MCP server for request: {}", request.getRequestId());
        
        return webClientBuilder.build()
                .post()
                .uri(mcpBaseUrl + "/api/process")
                .header("Content-Type", "application/json")
                .bodyValue(createMCPRequest(request))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> extractTextFromResponse(response))
                .timeout(Duration.ofMinutes(5))
                .doOnSuccess(response -> logger.info("MCP request processing completed for request: {}", request.getRequestId()))
                .doOnError(error -> logger.error("MCP request processing failed for request: {}", request.getRequestId(), error));
    }
    
    /**
     * Get context from MCP server
     * 
     * @param contextType the type of context needed
     * @param parameters context parameters
     * @return context data
     */
    public Mono<Map<String, Object>> getContext(String contextType, Map<String, Object> parameters) {
        logger.info("Getting context from MCP server: {}", contextType);
        
        return webClientBuilder.build()
                .post()
                .uri(mcpBaseUrl + "/api/context")
                .header("Content-Type", "application/json")
                .bodyValue(Map.of(
                    "context_type", contextType,
                    "parameters", parameters
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(30))
                .doOnSuccess(response -> logger.info("MCP context retrieved successfully: {}", contextType))
                .doOnError(error -> logger.error("Failed to get MCP context: {}", contextType, error));
    }
    
    /**
     * Get IoT device context from MCP server
     * 
     * @param deviceId the device ID
     * @return device context
     */
    public Mono<Map<String, Object>> getDeviceContext(String deviceId) {
        logger.info("Getting device context from MCP server for device: {}", deviceId);
        
        return getContext("iot_device", Map.of("device_id", deviceId));
    }
    
    /**
     * Get IoT data context from MCP server
     * 
     * @param dataType the type of data
     * @param timeRange time range for data
     * @return data context
     */
    public Mono<Map<String, Object>> getDataContext(String dataType, Map<String, Object> timeRange) {
        logger.info("Getting data context from MCP server for data type: {}", dataType);
        
        Map<String, Object> parameters = Map.of(
            "data_type", dataType,
            "time_range", timeRange
        );
        
        return getContext("iot_data", parameters);
    }
    
    /**
     * Get system context from MCP server
     * 
     * @return system context
     */
    public Mono<Map<String, Object>> getSystemContext() {
        logger.info("Getting system context from MCP server");
        
        return getContext("system", Map.of());
    }
    
    /**
     * Execute tool through MCP server
     * 
     * @param toolName the tool name
     * @param parameters tool parameters
     * @return tool execution result
     */
    public Mono<Map<String, Object>> executeTool(String toolName, Map<String, Object> parameters) {
        logger.info("Executing tool through MCP server: {}", toolName);
        
        return webClientBuilder.build()
                .post()
                .uri(mcpBaseUrl + "/api/tools/execute")
                .header("Content-Type", "application/json")
                .bodyValue(Map.of(
                    "tool_name", toolName,
                    "parameters", parameters
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofMinutes(2))
                .doOnSuccess(response -> logger.info("MCP tool execution completed: {}", toolName))
                .doOnError(error -> logger.error("MCP tool execution failed: {}", toolName, error));
    }
    
    /**
     * List available tools from MCP server
     * 
     * @return list of available tools
     */
    public Mono<Map<String, Object>> listTools() {
        logger.info("Listing tools from MCP server");
        
        return webClientBuilder.build()
                .get()
                .uri(mcpBaseUrl + "/api/tools")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(30))
                .doOnSuccess(response -> logger.info("MCP tools listed successfully"))
                .doOnError(error -> logger.error("Failed to list MCP tools", error));
    }
    
    /**
     * Get MCP server status
     * 
     * @return server status
     */
    public Mono<Map<String, Object>> getServerStatus() {
        logger.info("Getting MCP server status");
        
        return webClientBuilder.build()
                .get()
                .uri(mcpBaseUrl + "/api/status")
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(10))
                .doOnSuccess(response -> logger.info("MCP server status retrieved successfully"))
                .doOnError(error -> logger.error("Failed to get MCP server status", error));
    }
    
    /**
     * Create MCP API request payload
     * 
     * @param request the AI request
     * @return MCP request payload
     */
    private Map<String, Object> createMCPRequest(AIRequest request) {
        return Map.of(
            "request_id", request.getRequestId(),
            "user_id", request.getUserId(),
            "prompt", request.getPrompt(),
            "context", request.getContext() != null ? request.getContext() : "",
            "request_type", request.getRequestType().name(),
            "model_name", request.getModelName() != null ? request.getModelName() : "default",
            "parameters", Map.of(
                "temperature", request.getTemperature() != null ? request.getTemperature() : 0.7,
                "max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 1000,
                "top_p", request.getTopP() != null ? request.getTopP() : 1.0
            ),
            "session_id", request.getSessionId() != null ? request.getSessionId() : "",
            "conversation_id", request.getConversationId() != null ? request.getConversationId() : ""
        );
    }
    
    /**
     * Extract text from MCP response
     * 
     * @param response the MCP response
     * @return extracted text
     */
    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> response) {
        try {
            return (String) response.get("response");
        } catch (Exception e) {
            logger.error("Error extracting text from MCP response", e);
            return "Error processing response";
        }
    }
}
