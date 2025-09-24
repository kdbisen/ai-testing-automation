package com.iot.platform.chaos.model;

/**
 * Chaos Experiment Status Enumeration
 * 
 * Represents the various states a chaos experiment can be in during its lifecycle.
 */
public enum ChaosExperimentStatus {
    
    /**
     * Experiment has been created but not started
     */
    CREATED("Created"),
    
    /**
     * Experiment is currently running
     */
    RUNNING("Running"),
    
    /**
     * Experiment has completed successfully
     */
    COMPLETED("Completed"),
    
    /**
     * Experiment has failed
     */
    FAILED("Failed"),
    
    /**
     * Experiment has been cancelled
     */
    CANCELLED("Cancelled"),
    
    /**
     * Experiment is paused
     */
    PAUSED("Paused"),
    
    /**
     * Experiment is scheduled for future execution
     */
    SCHEDULED("Scheduled");
    
    private final String displayName;
    
    ChaosExperimentStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if the status indicates the experiment is active
     * @return true if the experiment is active
     */
    public boolean isActive() {
        return this == RUNNING || this == PAUSED;
    }
    
    /**
     * Check if the status indicates the experiment is terminal
     * @return true if the status is terminal
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }
    
    /**
     * Check if the status indicates the experiment can be started
     * @return true if the experiment can be started
     */
    public boolean canStart() {
        return this == CREATED || this == SCHEDULED || this == PAUSED;
    }
    
    /**
     * Check if the status indicates the experiment can be stopped
     * @return true if the experiment can be stopped
     */
    public boolean canStop() {
        return this == RUNNING || this == PAUSED;
    }
}
