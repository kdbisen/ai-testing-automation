package com.iot.platform.ai.model;

/**
 * AI Request Type Enumeration
 * 
 * Represents different types of AI requests that can be made
 * in the IoT platform for various use cases.
 */
public enum AIRequestType {
    
    /**
     * Text generation and completion
     */
    TEXT_GENERATION("Text Generation", "Generate text based on prompt"),
    
    /**
     * Chat conversation
     */
    CHAT("Chat", "Interactive chat conversation"),
    
    /**
     * Code generation
     */
    CODE_GENERATION("Code Generation", "Generate code based on requirements"),
    
    /**
     * Data analysis and insights
     */
    DATA_ANALYSIS("Data Analysis", "Analyze IoT data and provide insights"),
    
    /**
     * Device troubleshooting
     */
    DEVICE_TROUBLESHOOTING("Device Troubleshooting", "Help troubleshoot IoT device issues"),
    
    /**
     * Predictive maintenance
     */
    PREDICTIVE_MAINTENANCE("Predictive Maintenance", "Predict device maintenance needs"),
    
    /**
     * Anomaly detection
     */
    ANOMALY_DETECTION("Anomaly Detection", "Detect anomalies in device behavior"),
    
    /**
     * Natural language query
     */
    NATURAL_LANGUAGE_QUERY("Natural Language Query", "Query IoT data using natural language"),
    
    /**
     * Report generation
     */
    REPORT_GENERATION("Report Generation", "Generate reports from IoT data"),
    
    /**
     * Alert analysis
     */
    ALERT_ANALYSIS("Alert Analysis", "Analyze and categorize alerts"),
    
    /**
     * Configuration assistance
     */
    CONFIGURATION_ASSISTANCE("Configuration Assistance", "Help configure IoT devices"),
    
    /**
     * Documentation generation
     */
    DOCUMENTATION_GENERATION("Documentation Generation", "Generate documentation"),
    
    /**
     * Translation
     */
    TRANSLATION("Translation", "Translate text between languages"),
    
    /**
     * Summarization
     */
    SUMMARIZATION("Summarization", "Summarize long text or data"),
    
    /**
     * Question answering
     */
    QUESTION_ANSWERING("Question Answering", "Answer questions about IoT platform"),
    
    /**
     * Custom request
     */
    CUSTOM("Custom", "Custom AI request type");
    
    private final String displayName;
    private final String description;
    
    AIRequestType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this request type requires IoT context
     * @return true if requires IoT context
     */
    public boolean requiresIoTContext() {
        return this == DATA_ANALYSIS ||
               this == DEVICE_TROUBLESHOOTING ||
               this == PREDICTIVE_MAINTENANCE ||
               this == ANOMALY_DETECTION ||
               this == NATURAL_LANGUAGE_QUERY ||
               this == REPORT_GENERATION ||
               this == ALERT_ANALYSIS ||
               this == CONFIGURATION_ASSISTANCE;
    }
    
    /**
     * Check if this request type supports streaming
     * @return true if supports streaming
     */
    public boolean supportsStreaming() {
        return this == TEXT_GENERATION ||
               this == CHAT ||
               this == CODE_GENERATION ||
               this == DOCUMENTATION_GENERATION ||
               this == REPORT_GENERATION;
    }
    
    /**
     * Check if this request type is interactive
     * @return true if interactive
     */
    public boolean isInteractive() {
        return this == CHAT ||
               this == DEVICE_TROUBLESHOOTING ||
               this == CONFIGURATION_ASSISTANCE ||
               this == QUESTION_ANSWERING;
    }
    
    /**
     * Get the priority level for this request type
     * @return priority level
     */
    public PriorityLevel getPriorityLevel() {
        switch (this) {
            case DEVICE_TROUBLESHOOTING:
            case ANOMALY_DETECTION:
            case ALERT_ANALYSIS:
                return PriorityLevel.HIGH;
            case PREDICTIVE_MAINTENANCE:
            case DATA_ANALYSIS:
            case NATURAL_LANGUAGE_QUERY:
                return PriorityLevel.MEDIUM;
            case TEXT_GENERATION:
            case CHAT:
            case CODE_GENERATION:
            case DOCUMENTATION_GENERATION:
            case TRANSLATION:
            case SUMMARIZATION:
            case QUESTION_ANSWERING:
            case REPORT_GENERATION:
            case CONFIGURATION_ASSISTANCE:
            case CUSTOM:
                return PriorityLevel.LOW;
            default:
                return PriorityLevel.MEDIUM;
        }
    }
    
    /**
     * Priority level enumeration
     */
    public enum PriorityLevel {
        LOW("Low Priority"),
        MEDIUM("Medium Priority"),
        HIGH("High Priority");
        
        private final String displayName;
        
        PriorityLevel(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
