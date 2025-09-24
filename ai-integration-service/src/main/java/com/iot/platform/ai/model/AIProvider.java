package com.iot.platform.ai.model;

/**
 * AI Provider Enumeration
 * 
 * Represents different AI providers and services that can be used
 * for AI requests in the IoT platform.
 */
public enum AIProvider {
    
    /**
     * OpenAI GPT models
     */
    OPENAI("OpenAI", "OpenAI GPT models", "https://api.openai.com/v1"),
    
    /**
     * Azure OpenAI Service
     */
    AZURE_OPENAI("Azure OpenAI", "Microsoft Azure OpenAI Service", "https://your-resource.openai.azure.com"),
    
    /**
     * AWS Bedrock
     */
    AWS_BEDROCK("AWS Bedrock", "Amazon Bedrock AI service", "https://bedrock-runtime.us-east-1.amazonaws.com"),
    
    /**
     * Google AI (Gemini)
     */
    GOOGLE_AI("Google AI", "Google Gemini AI models", "https://generativelanguage.googleapis.com"),
    
    /**
     * Anthropic Claude
     */
    ANTHROPIC("Anthropic", "Anthropic Claude models", "https://api.anthropic.com"),
    
    /**
     * Ollama (Local/Open Source)
     */
    OLLAMA("Ollama", "Local Ollama models", "http://localhost:11434"),
    
    /**
     * Hugging Face
     */
    HUGGING_FACE("Hugging Face", "Hugging Face models", "https://api-inference.huggingface.co"),
    
    /**
     * Local LLM (Custom deployment)
     */
    LOCAL_LLM("Local LLM", "Local custom LLM deployment", "http://localhost:8000"),
    
    /**
     * MCP Server
     */
    MCP_SERVER("MCP Server", "Model Context Protocol server", "http://localhost:3000"),
    
    /**
     * Custom AI Provider
     */
    CUSTOM("Custom", "Custom AI provider", "http://localhost:8080");
    
    private final String displayName;
    private final String description;
    private final String baseUrl;
    
    AIProvider(String displayName, String description, String baseUrl) {
        this.displayName = displayName;
        this.description = description;
        this.baseUrl = baseUrl;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    /**
     * Check if this provider is cloud-based
     * @return true if cloud-based
     */
    public boolean isCloudProvider() {
        return this == OPENAI || 
               this == AZURE_OPENAI || 
               this == AWS_BEDROCK || 
               this == GOOGLE_AI || 
               this == ANTHROPIC ||
               this == HUGGING_FACE;
    }
    
    /**
     * Check if this provider is local/self-hosted
     * @return true if local
     */
    public boolean isLocalProvider() {
        return this == OLLAMA || 
               this == LOCAL_LLM || 
               this == MCP_SERVER || 
               this == CUSTOM;
    }
    
    /**
     * Check if this provider supports streaming
     * @return true if supports streaming
     */
    public boolean supportsStreaming() {
        return this == OPENAI || 
               this == AZURE_OPENAI || 
               this == AWS_BEDROCK || 
               this == GOOGLE_AI || 
               this == ANTHROPIC ||
               this == OLLAMA;
    }
    
    /**
     * Check if this provider requires API key
     * @return true if requires API key
     */
    public boolean requiresApiKey() {
        return this == OPENAI || 
               this == AZURE_OPENAI || 
               this == AWS_BEDROCK || 
               this == GOOGLE_AI || 
               this == ANTHROPIC ||
               this == HUGGING_FACE;
    }
    
    /**
     * Get the default model for this provider
     * @return default model name
     */
    public String getDefaultModel() {
        switch (this) {
            case OPENAI:
                return "gpt-4o";
            case AZURE_OPENAI:
                return "gpt-4";
            case AWS_BEDROCK:
                return "anthropic.claude-3-sonnet-20240229-v1:0";
            case GOOGLE_AI:
                return "gemini-1.5-pro";
            case ANTHROPIC:
                return "claude-3-sonnet-20240229";
            case OLLAMA:
                return "llama3.1";
            case HUGGING_FACE:
                return "microsoft/DialoGPT-large";
            case LOCAL_LLM:
                return "custom-model";
            case MCP_SERVER:
                return "mcp-model";
            case CUSTOM:
                return "custom";
            default:
                return "unknown";
        }
    }
}
