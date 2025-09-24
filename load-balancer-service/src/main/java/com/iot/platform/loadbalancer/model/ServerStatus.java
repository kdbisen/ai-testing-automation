package com.iot.platform.loadbalancer.model;

/**
 * Server Status Enumeration
 * 
 * Represents the different states a backend server can be in
 * within the load balancer pool.
 */
public enum ServerStatus {
    
    /**
     * Server is active and healthy
     */
    ACTIVE("Active", "Server is active and healthy"),
    
    /**
     * Server is unhealthy and should not receive traffic
     */
    UNHEALTHY("Unhealthy", "Server is unhealthy and should not receive traffic"),
    
    /**
     * Server is in maintenance mode
     */
    MAINTENANCE("Maintenance", "Server is in maintenance mode"),
    
    /**
     * Server is disabled
     */
    DISABLED("Disabled", "Server is disabled"),
    
    /**
     * Server is draining existing connections
     */
    DRAINING("Draining", "Server is draining existing connections"),
    
    /**
     * Server is overloaded
     */
    OVERLOADED("Overloaded", "Server is overloaded"),
    
    /**
     * Server status is unknown
     */
    UNKNOWN("Unknown", "Server status is unknown");
    
    private final String displayName;
    private final String description;
    
    ServerStatus(String displayName, String description) {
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
     * Check if the server can receive new requests
     * @return true if can receive requests
     */
    public boolean canReceiveRequests() {
        return this == ACTIVE;
    }
    
    /**
     * Check if the server is available for load balancing
     * @return true if available
     */
    public boolean isAvailable() {
        return this == ACTIVE || this == DRAINING;
    }
    
    /**
     * Check if the server is healthy
     * @return true if healthy
     */
    public boolean isHealthy() {
        return this == ACTIVE;
    }
    
    /**
     * Check if the server is in maintenance
     * @return true if in maintenance
     */
    public boolean isInMaintenance() {
        return this == MAINTENANCE;
    }
    
    /**
     * Check if the server is disabled
     * @return true if disabled
     */
    public boolean isDisabled() {
        return this == DISABLED;
    }
    
    /**
     * Check if the server is draining
     * @return true if draining
     */
    public boolean isDraining() {
        return this == DRAINING;
    }
    
    /**
     * Check if the server is overloaded
     * @return true if overloaded
     */
    public boolean isOverloaded() {
        return this == OVERLOADED;
    }
}
