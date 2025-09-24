package com.iot.platform.ai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * AI Request Entity
 * 
 * Represents an AI request with context, parameters, and metadata
 * for tracking and analytics purposes.
 */
@Entity
@Table(name = "ai_requests")
public class AIRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "request_id", unique = true, nullable = false)
    private String requestId;
    
    @NotBlank
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @NotBlank
    @Column(name = "prompt", columnDefinition = "TEXT", nullable = false)
    private String prompt;
    
    @Column(name = "context", columnDefinition = "TEXT")
    private String context;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ai_provider", nullable = false)
    private AIProvider aiProvider;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private AIRequestType requestType;
    
    @Column(name = "model_name")
    private String modelName;
    
    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters; // JSON parameters
    
    @Column(name = "max_tokens")
    private Integer maxTokens;
    
    @Column(name = "temperature")
    private Double temperature;
    
    @Column(name = "top_p")
    private Double topP;
    
    @Column(name = "frequency_penalty")
    private Double frequencyPenalty;
    
    @Column(name = "presence_penalty")
    private Double presencePenalty;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AIRequestStatus status;
    
    @Column(name = "response", columnDefinition = "TEXT")
    private String response;
    
    @Column(name = "tokens_used")
    private Integer tokensUsed;
    
    @Column(name = "cost")
    private Double cost;
    
    @Column(name = "latency_ms")
    private Long latencyMs;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "conversation_id")
    private String conversationId;
    
    // Constructors
    public AIRequest() {
        this.createdAt = LocalDateTime.now();
        this.status = AIRequestStatus.PENDING;
        this.temperature = 0.7;
        this.topP = 1.0;
        this.frequencyPenalty = 0.0;
        this.presencePenalty = 0.0;
    }
    
    public AIRequest(String requestId, String userId, String prompt, AIProvider aiProvider, AIRequestType requestType) {
        this();
        this.requestId = requestId;
        this.userId = userId;
        this.prompt = prompt;
        this.aiProvider = aiProvider;
        this.requestType = requestType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getPrompt() {
        return prompt;
    }
    
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
    
    public String getContext() {
        return context;
    }
    
    public void setContext(String context) {
        this.context = context;
    }
    
    public AIProvider getAiProvider() {
        return aiProvider;
    }
    
    public void setAiProvider(AIProvider aiProvider) {
        this.aiProvider = aiProvider;
    }
    
    public AIRequestType getRequestType() {
        return requestType;
    }
    
    public void setRequestType(AIRequestType requestType) {
        this.requestType = requestType;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    
    public String getParameters() {
        return parameters;
    }
    
    public void setParameters(String parameters) {
        this.parameters = parameters;
    }
    
    public Integer getMaxTokens() {
        return maxTokens;
    }
    
    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }
    
    public Double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
    
    public Double getTopP() {
        return topP;
    }
    
    public void setTopP(Double topP) {
        this.topP = topP;
    }
    
    public Double getFrequencyPenalty() {
        return frequencyPenalty;
    }
    
    public void setFrequencyPenalty(Double frequencyPenalty) {
        this.frequencyPenalty = frequencyPenalty;
    }
    
    public Double getPresencePenalty() {
        return presencePenalty;
    }
    
    public void setPresencePenalty(Double presencePenalty) {
        this.presencePenalty = presencePenalty;
    }
    
    public AIRequestStatus getStatus() {
        return status;
    }
    
    public void setStatus(AIRequestStatus status) {
        this.status = status;
    }
    
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public Integer getTokensUsed() {
        return tokensUsed;
    }
    
    public void setTokensUsed(Integer tokensUsed) {
        this.tokensUsed = tokensUsed;
    }
    
    public Double getCost() {
        return cost;
    }
    
    public void setCost(Double cost) {
        this.cost = cost;
    }
    
    public Long getLatencyMs() {
        return latencyMs;
    }
    
    public void setLatencyMs(Long latencyMs) {
        this.latencyMs = latencyMs;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public String getConversationId() {
        return conversationId;
    }
    
    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }
    
    // Business methods
    public void markAsProcessing() {
        this.status = AIRequestStatus.PROCESSING;
    }
    
    public void markAsCompleted(String response, Integer tokensUsed, Double cost, Long latencyMs) {
        this.status = AIRequestStatus.COMPLETED;
        this.response = response;
        this.tokensUsed = tokensUsed;
        this.cost = cost;
        this.latencyMs = latencyMs;
        this.completedAt = LocalDateTime.now();
    }
    
    public void markAsFailed(String errorMessage) {
        this.status = AIRequestStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }
    
    public boolean isCompleted() {
        return this.status == AIRequestStatus.COMPLETED;
    }
    
    public boolean isFailed() {
        return this.status == AIRequestStatus.FAILED;
    }
    
    public boolean isProcessing() {
        return this.status == AIRequestStatus.PROCESSING;
    }
    
    @Override
    public String toString() {
        return "AIRequest{" +
                "id=" + id +
                ", requestId='" + requestId + '\'' +
                ", userId='" + userId + '\'' +
                ", aiProvider=" + aiProvider +
                ", requestType=" + requestType +
                ", status=" + status +
                ", tokensUsed=" + tokensUsed +
                ", cost=" + cost +
                '}';
    }
}
