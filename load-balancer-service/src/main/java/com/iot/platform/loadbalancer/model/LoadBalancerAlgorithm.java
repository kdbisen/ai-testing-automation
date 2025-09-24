package com.iot.platform.loadbalancer.model;

/**
 * Load Balancer Algorithm Enumeration
 * 
 * Represents different load balancing algorithms that can be used
 * for distributing traffic across multiple backend servers.
 */
public enum LoadBalancerAlgorithm {
    
    /**
     * Round Robin - Distributes requests evenly across all servers
     */
    ROUND_ROBIN("Round Robin", "Distributes requests evenly across all servers"),
    
    /**
     * Weighted Round Robin - Distributes requests based on server weights
     */
    WEIGHTED_ROUND_ROBIN("Weighted Round Robin", "Distributes requests based on server weights"),
    
    /**
     * Least Connections - Routes to server with fewest active connections
     */
    LEAST_CONNECTIONS("Least Connections", "Routes to server with fewest active connections"),
    
    /**
     * Weighted Least Connections - Routes based on connections and weights
     */
    WEIGHTED_LEAST_CONNECTIONS("Weighted Least Connections", "Routes based on connections and weights"),
    
    /**
     * IP Hash - Routes based on client IP hash for session affinity
     */
    IP_HASH("IP Hash", "Routes based on client IP hash for session affinity"),
    
    /**
     * URL Hash - Routes based on URL hash for consistent routing
     */
    URL_HASH("URL Hash", "Routes based on URL hash for consistent routing"),
    
    /**
     * Random - Randomly selects a server
     */
    RANDOM("Random", "Randomly selects a server"),
    
    /**
     * Least Response Time - Routes to server with lowest response time
     */
    LEAST_RESPONSE_TIME("Least Response Time", "Routes to server with lowest response time"),
    
    /**
     * Geographic - Routes based on geographic proximity
     */
    GEOGRAPHIC("Geographic", "Routes based on geographic proximity"),
    
    /**
     * Custom - Custom algorithm implementation
     */
    CUSTOM("Custom", "Custom algorithm implementation");
    
    private final String displayName;
    private final String description;
    
    LoadBalancerAlgorithm(String displayName, String description) {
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
     * Check if this algorithm supports session affinity
     * @return true if supports session affinity
     */
    public boolean supportsSessionAffinity() {
        return this == IP_HASH || 
               this == URL_HASH || 
               this == GEOGRAPHIC;
    }
    
    /**
     * Check if this algorithm requires server weights
     * @return true if requires server weights
     */
    public boolean requiresWeights() {
        return this == WEIGHTED_ROUND_ROBIN || 
               this == WEIGHTED_LEAST_CONNECTIONS;
    }
    
    /**
     * Check if this algorithm requires performance metrics
     * @return true if requires performance metrics
     */
    public boolean requiresMetrics() {
        return this == LEAST_CONNECTIONS || 
               this == WEIGHTED_LEAST_CONNECTIONS || 
               this == LEAST_RESPONSE_TIME;
    }
    
    /**
     * Check if this algorithm is deterministic
     * @return true if deterministic
     */
    public boolean isDeterministic() {
        return this == ROUND_ROBIN || 
               this == WEIGHTED_ROUND_ROBIN || 
               this == IP_HASH || 
               this == URL_HASH || 
               this == GEOGRAPHIC;
    }
    
    /**
     * Get the default algorithm
     * @return default algorithm
     */
    public static LoadBalancerAlgorithm getDefault() {
        return ROUND_ROBIN;
    }
}
