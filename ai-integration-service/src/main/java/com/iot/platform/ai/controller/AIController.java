package com.iot.platform.ai.controller;

import com.iot.platform.ai.model.AIRequest;
import com.iot.platform.ai.model.AIProvider;
import com.iot.platform.ai.model.AIRequestType;
import com.iot.platform.ai.service.AIOrchestrationService;
import com.iot.platform.ai.service.MCPService;
import com.iot.platform.ai.service.OllamaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * AI Integration Controller
 * 
 * REST API endpoints for AI integration services including
 * OpenAI, Ollama, MCP servers, and other AI providers.
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {
    
    private static final Logger logger = LoggerFactory.getLogger(AIController.class);
    
    @Autowired
    private AIOrchestrationService aiOrchestrationService;
    
    @Autowired
    private OllamaService ollamaService;
    
    @Autowired
    private MCPService mcpService;
    
    /**
     * Generate text using AI
     * 
     * @param request the AI request
     * @return generated text
     */
    @PostMapping("/generate")
    public Mono<ResponseEntity<Map<String, Object>>> generateText(@RequestBody AIRequest request) {
        logger.info("Received AI generation request: {}", request.getRequestId());
        
        return aiOrchestrationService.processAIRequest(request)
                .map(response -> ResponseEntity.ok(Map.of(
                    "requestId", request.getRequestId(),
                    "response", response,
                    "provider", request.getAiProvider().name(),
                    "model", request.getModelName(),
                    "tokensUsed", request.getTokensUsed(),
                    "cost", request.getCost(),
                    "latencyMs", request.getLatencyMs()
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "AI request failed",
                    "requestId", request.getRequestId()
                )));
    }
    
    /**
     * Chat with AI
     * 
     * @param request the chat request
     * @return chat response
     */
    @PostMapping("/chat")
    public Mono<ResponseEntity<Map<String, Object>>> chat(@RequestBody AIRequest request) {
        logger.info("Received AI chat request: {}", request.getRequestId());
        
        // Set request type to chat
        request.setRequestType(AIRequestType.CHAT);
        
        return aiOrchestrationService.processAIRequest(request)
                .map(response -> ResponseEntity.ok(Map.of(
                    "requestId", request.getRequestId(),
                    "response", response,
                    "provider", request.getAiProvider().name(),
                    "model", request.getModelName(),
                    "sessionId", request.getSessionId(),
                    "conversationId", request.getConversationId()
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "AI chat failed",
                    "requestId", request.getRequestId()
                )));
    }
    
    /**
     * Analyze IoT data using AI
     * 
     * @param request the data analysis request
     * @return analysis response
     */
    @PostMapping("/analyze-data")
    public Mono<ResponseEntity<Map<String, Object>>> analyzeData(@RequestBody AIRequest request) {
        logger.info("Received IoT data analysis request: {}", request.getRequestId());
        
        // Set request type to data analysis
        request.setRequestType(AIRequestType.DATA_ANALYSIS);
        
        return aiOrchestrationService.processAIRequest(request)
                .map(response -> ResponseEntity.ok(Map.of(
                    "requestId", request.getRequestId(),
                    "analysis", response,
                    "provider", request.getAiProvider().name(),
                    "model", request.getModelName()
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Data analysis failed",
                    "requestId", request.getRequestId()
                )));
    }
    
    /**
     * Troubleshoot IoT device using AI
     * 
     * @param request the troubleshooting request
     * @return troubleshooting response
     */
    @PostMapping("/troubleshoot-device")
    public Mono<ResponseEntity<Map<String, Object>>> troubleshootDevice(@RequestBody AIRequest request) {
        logger.info("Received device troubleshooting request: {}", request.getRequestId());
        
        // Set request type to device troubleshooting
        request.setRequestType(AIRequestType.DEVICE_TROUBLESHOOTING);
        
        return aiOrchestrationService.processAIRequest(request)
                .map(response -> ResponseEntity.ok(Map.of(
                    "requestId", request.getRequestId(),
                    "troubleshooting", response,
                    "provider", request.getAiProvider().name(),
                    "model", request.getModelName()
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Device troubleshooting failed",
                    "requestId", request.getRequestId()
                )));
    }
    
    /**
     * Generate code using AI
     * 
     * @param request the code generation request
     * @return generated code
     */
    @PostMapping("/generate-code")
    public Mono<ResponseEntity<Map<String, Object>>> generateCode(@RequestBody AIRequest request) {
        logger.info("Received code generation request: {}", request.getRequestId());
        
        // Set request type to code generation
        request.setRequestType(AIRequestType.CODE_GENERATION);
        
        return aiOrchestrationService.processAIRequest(request)
                .map(response -> ResponseEntity.ok(Map.of(
                    "requestId", request.getRequestId(),
                    "code", response,
                    "provider", request.getAiProvider().name(),
                    "model", request.getModelName()
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Code generation failed",
                    "requestId", request.getRequestId()
                )));
    }
    
    /**
     * List available Ollama models
     * 
     * @return list of models
     */
    @GetMapping("/ollama/models")
    public Mono<ResponseEntity<Map<String, Object>>> listOllamaModels() {
        logger.info("Listing Ollama models");
        
        return ollamaService.listModels()
                .map(models -> ResponseEntity.ok(Map.of("models", models)))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of("error", "Failed to list Ollama models")));
    }
    
    /**
     * Pull Ollama model
     * 
     * @param modelName the model name
     * @return pull status
     */
    @PostMapping("/ollama/pull/{modelName}")
    public Mono<ResponseEntity<Map<String, Object>>> pullOllamaModel(@PathVariable String modelName) {
        logger.info("Pulling Ollama model: {}", modelName);
        
        return ollamaService.pullModel(modelName)
                .map(status -> ResponseEntity.ok(Map.of(
                    "model", modelName,
                    "status", status
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to pull Ollama model",
                    "model", modelName
                )));
    }
    
    /**
     * Get MCP server status
     * 
     * @return server status
     */
    @GetMapping("/mcp/status")
    public Mono<ResponseEntity<Map<String, Object>>> getMCPStatus() {
        logger.info("Getting MCP server status");
        
        return mcpService.getServerStatus()
                .map(status -> ResponseEntity.ok(Map.of("status", status)))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of("error", "Failed to get MCP server status")));
    }
    
    /**
     * List MCP tools
     * 
     * @return list of tools
     */
    @GetMapping("/mcp/tools")
    public Mono<ResponseEntity<Map<String, Object>>> listMCPTools() {
        logger.info("Listing MCP tools");
        
        return mcpService.listTools()
                .map(tools -> ResponseEntity.ok(Map.of("tools", tools)))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of("error", "Failed to list MCP tools")));
    }
    
    /**
     * Get device context from MCP
     * 
     * @param deviceId the device ID
     * @return device context
     */
    @GetMapping("/mcp/context/device/{deviceId}")
    public Mono<ResponseEntity<Map<String, Object>>> getDeviceContext(@PathVariable String deviceId) {
        logger.info("Getting device context for device: {}", deviceId);
        
        return mcpService.getDeviceContext(deviceId)
                .map(context -> ResponseEntity.ok(Map.of(
                    "deviceId", deviceId,
                    "context", context
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to get device context",
                    "deviceId", deviceId
                )));
    }
    
    /**
     * Execute MCP tool
     * 
     * @param toolName the tool name
     * @param parameters the tool parameters
     * @return tool execution result
     */
    @PostMapping("/mcp/tools/{toolName}/execute")
    public Mono<ResponseEntity<Map<String, Object>>> executeMCPTool(
            @PathVariable String toolName,
            @RequestBody Map<String, Object> parameters) {
        logger.info("Executing MCP tool: {}", toolName);
        
        return mcpService.executeTool(toolName, parameters)
                .map(result -> ResponseEntity.ok(Map.of(
                    "tool", toolName,
                    "result", result
                )))
                .onErrorReturn(ResponseEntity.badRequest().body(Map.of(
                    "error", "Failed to execute MCP tool",
                    "tool", toolName
                )));
    }
    
    /**
     * Health check endpoint
     * 
     * @return health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "AI Integration Service",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
