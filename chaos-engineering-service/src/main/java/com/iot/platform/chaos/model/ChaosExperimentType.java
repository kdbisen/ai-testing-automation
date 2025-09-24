package com.iot.platform.chaos.model;

/**
 * Chaos Experiment Type Enumeration
 * 
 * Defines the different types of chaos experiments that can be performed
 * on the IoT platform to test resilience and fault tolerance.
 */
public enum ChaosExperimentType {
    
    /**
     * Pod failure - randomly kill pods to test service resilience
     */
    POD_FAILURE("Pod Failure", "Randomly kill pods to test service resilience"),
    
    /**
     * Network latency - introduce network delays
     */
    NETWORK_LATENCY("Network Latency", "Introduce network delays to test timeout handling"),
    
    /**
     * Network packet loss - simulate network packet loss
     */
    NETWORK_PACKET_LOSS("Network Packet Loss", "Simulate network packet loss"),
    
    /**
     * CPU stress - consume CPU resources
     */
    CPU_STRESS("CPU Stress", "Consume CPU resources to test performance under load"),
    
    /**
     * Memory stress - consume memory resources
     */
    MEMORY_STRESS("Memory Stress", "Consume memory resources to test memory handling"),
    
    /**
     * Disk stress - consume disk space
     */
    DISK_STRESS("Disk Stress", "Consume disk space to test disk handling"),
    
    /**
     * Database connection failure - simulate database unavailability
     */
    DATABASE_CONNECTION_FAILURE("Database Connection Failure", "Simulate database unavailability"),
    
    /**
     * Service unavailability - simulate service downtime
     */
    SERVICE_UNAVAILABILITY("Service Unavailability", "Simulate service downtime"),
    
    /**
     * JVM heap stress - consume JVM heap memory
     */
    JVM_HEAP_STRESS("JVM Heap Stress", "Consume JVM heap memory"),
    
    /**
     * Thread pool exhaustion - exhaust thread pools
     */
    THREAD_POOL_EXHAUSTION("Thread Pool Exhaustion", "Exhaust thread pools"),
    
    /**
     * Circuit breaker testing - test circuit breaker behavior
     */
    CIRCUIT_BREAKER_TESTING("Circuit Breaker Testing", "Test circuit breaker behavior"),
    
    /**
     * Timeout testing - test timeout handling
     */
    TIMEOUT_TESTING("Timeout Testing", "Test timeout handling"),
    
    /**
     * Load testing - test under high load
     */
    LOAD_TESTING("Load Testing", "Test under high load"),
    
    /**
     * Chaos Monkey - random failures
     */
    CHAOS_MONKEY("Chaos Monkey", "Random failures using Chaos Monkey"),
    
    /**
     * Custom experiment - user-defined experiment
     */
    CUSTOM("Custom Experiment", "User-defined experiment");
    
    private final String displayName;
    private final String description;
    
    ChaosExperimentType(String displayName, String description) {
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
     * Check if this experiment type affects infrastructure
     * @return true if it affects infrastructure
     */
    public boolean isInfrastructureExperiment() {
        return this == POD_FAILURE || 
               this == NETWORK_LATENCY || 
               this == NETWORK_PACKET_LOSS ||
               this == CPU_STRESS ||
               this == MEMORY_STRESS ||
               this == DISK_STRESS;
    }
    
    /**
     * Check if this experiment type affects application
     * @return true if it affects application
     */
    public boolean isApplicationExperiment() {
        return this == DATABASE_CONNECTION_FAILURE ||
               this == SERVICE_UNAVAILABILITY ||
               this == JVM_HEAP_STRESS ||
               this == THREAD_POOL_EXHAUSTION ||
               this == CIRCUIT_BREAKER_TESTING ||
               this == TIMEOUT_TESTING ||
               this == LOAD_TESTING ||
               this == CHAOS_MONKEY;
    }
    
    /**
     * Check if this experiment type is safe for production
     * @return true if safe for production
     */
    public boolean isProductionSafe() {
        return this == NETWORK_LATENCY ||
               this == CPU_STRESS ||
               this == MEMORY_STRESS ||
               this == CIRCUIT_BREAKER_TESTING ||
               this == TIMEOUT_TESTING ||
               this == LOAD_TESTING;
    }
    
    /**
     * Get the risk level of this experiment type
     * @return the risk level
     */
    public RiskLevel getRiskLevel() {
        switch (this) {
            case POD_FAILURE:
            case SERVICE_UNAVAILABILITY:
            case DATABASE_CONNECTION_FAILURE:
                return RiskLevel.HIGH;
            case NETWORK_LATENCY:
            case NETWORK_PACKET_LOSS:
            case CPU_STRESS:
            case MEMORY_STRESS:
            case DISK_STRESS:
                return RiskLevel.MEDIUM;
            case CIRCUIT_BREAKER_TESTING:
            case TIMEOUT_TESTING:
            case LOAD_TESTING:
            case CHAOS_MONKEY:
                return RiskLevel.LOW;
            default:
                return RiskLevel.MEDIUM;
        }
    }
    
    /**
     * Risk level enumeration
     */
    public enum RiskLevel {
        LOW("Low Risk"),
        MEDIUM("Medium Risk"),
        HIGH("High Risk");
        
        private final String displayName;
        
        RiskLevel(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
