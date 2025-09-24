package com.iot.platform.ai.model;

/**
 * AI Request Status Enumeration
 * 
 * Represents the various states an AI request can be in during its lifecycle.
 */
public enum AIRequestStatus {
    
    /**
     * Request is pending processing
     */
    PENDING("Pending"),
    
    /**
     * Request is currently being processed
     */
    PROCESSING("Processing"),
    
    /**
     * Request has been completed successfully
     */
    COMPLETED("Completed"),
    
    /**
     * Request has failed
     */
    FAILED("Failed"),
    
    /**
     * Request has been cancelled
     */
    CANCELLED("Cancelled"),
    
    /**
     * Request is queued for processing
     */
    QUEUED("Queued"),
    
    /**
     * Request is being retried
     */
    RETRYING("Retrying"),
    
    /**
     * Request has timed out
     */
    TIMEOUT("Timeout");
    
    private final String displayName;
    
    AIRequestStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if the status indicates the request is active
     * @return true if the request is active
     */
    public boolean isActive() {
        return this == PENDING || 
               this == PROCESSING || 
               this == QUEUED || 
               this == RETRYING;
    }
    
    /**
     * Check if the status indicates the request is terminal
     * @return true if the status is terminal
     */
    public boolean isTerminal() {
        return this == COMPLETED || 
               this == FAILED || 
               this == CANCELLED || 
               this == TIMEOUT;
    }
    
    /**
     * Check if the status indicates the request can be retried
     * @return true if the request can be retried
     */
    public boolean canRetry() {
        return this == FAILED || 
               this == TIMEOUT;
    }
    
    /**
     * Check if the status indicates the request is successful
     * @return true if the request is successful
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }
    
    /**
     * Check if the status indicates the request is in error state
     * @return true if the request is in error state
     */
    public boolean isError() {
        return this == FAILED || 
               this == TIMEOUT;
    }
}
