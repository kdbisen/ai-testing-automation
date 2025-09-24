package com.iot.platform.device.saga;

/**
 * Saga Step Interface
 * 
 * Defines the contract for individual steps in a saga pattern.
 * Each step must be able to execute and compensate (rollback).
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public interface SagaStep {
    
    /**
     * Execute the saga step
     * @throws Exception if execution fails
     */
    void execute() throws Exception;
    
    /**
     * Compensate (rollback) the saga step
     * @throws Exception if compensation fails
     */
    void compensate() throws Exception;
    
    /**
     * Get the saga ID this step belongs to
     * @return saga ID
     */
    String getSagaId();
}
