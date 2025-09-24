package com.iot.platform.messagequeue.model;

/**
 * Message Status Enumeration
 * 
 * Represents the various states a message can be in during its lifecycle
 * in the message queue system.
 */
public enum MessageStatus {
    
    /**
     * Message is pending processing
     */
    PENDING("Pending"),
    
    /**
     * Message is currently being processed
     */
    PROCESSING("Processing"),
    
    /**
     * Message has been successfully processed
     */
    PROCESSED("Processed"),
    
    /**
     * Message processing failed
     */
    FAILED("Failed"),
    
    /**
     * Message has been moved to dead letter queue
     */
    DEAD_LETTER("Dead Letter"),
    
    /**
     * Message has expired and will not be processed
     */
    EXPIRED("Expired"),
    
    /**
     * Message has been cancelled
     */
    CANCELLED("Cancelled");
    
    private final String displayName;
    
    MessageStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if the status indicates the message is in a terminal state
     * @return true if the status is terminal
     */
    public boolean isTerminal() {
        return this == PROCESSED || 
               this == DEAD_LETTER || 
               this == EXPIRED || 
               this == CANCELLED;
    }
    
    /**
     * Check if the status indicates the message can be retried
     * @return true if the message can be retried
     */
    public boolean isRetryable() {
        return this == FAILED || this == PENDING;
    }
    
    /**
     * Check if the status indicates the message is being processed
     * @return true if the message is being processed
     */
    public boolean isProcessing() {
        return this == PROCESSING;
    }
}
