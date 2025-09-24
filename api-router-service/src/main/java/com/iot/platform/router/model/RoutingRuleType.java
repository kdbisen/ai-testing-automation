package com.iot.platform.router.model;

/**
 * Routing Rule Type Enumeration
 * 
 * Represents different types of routing rules that can be applied
 * for intelligent API routing.
 */
public enum RoutingRuleType {
    
    /**
     * Path-based routing
     */
    PATH_BASED("Path Based", "Route based on URL path patterns"),
    
    /**
     * Header-based routing
     */
    HEADER_BASED("Header Based", "Route based on HTTP headers"),
    
    /**
     * Query parameter-based routing
     */
    QUERY_BASED("Query Based", "Route based on query parameters"),
    
    /**
     * Geographic routing
     */
    GEOGRAPHIC("Geographic", "Route based on geographic location"),
    
    /**
     * Time-based routing
     */
    TIME_BASED("Time Based", "Route based on time conditions"),
    
    /**
     * Load-based routing
     */
    LOAD_BASED("Load Based", "Route based on server load"),
    
    /**
     * Performance-based routing
     */
    PERFORMANCE_BASED("Performance Based", "Route based on performance metrics"),
    
    /**
     * User-based routing
     */
    USER_BASED("User Based", "Route based on user characteristics"),
    
    /**
     * Device-based routing
     */
    DEVICE_BASED("Device Based", "Route based on device type or characteristics"),
    
    /**
     * Content-based routing
     */
    CONTENT_BASED("Content Based", "Route based on request content"),
    
    /**
     * A/B testing routing
     */
    AB_TESTING("A/B Testing", "Route for A/B testing scenarios"),
    
    /**
     * Version-based routing
     */
    VERSION_BASED("Version Based", "Route based on API version"),
    
    /**
     * Custom routing
     */
    CUSTOM("Custom", "Custom routing logic");
    
    private final String displayName;
    private final String description;
    
    RoutingRuleType(String displayName, String description) {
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
     * Check if this rule type requires real-time data
     * @return true if requires real-time data
     */
    public boolean requiresRealTimeData() {
        return this == LOAD_BASED || 
               this == PERFORMANCE_BASED || 
               this == GEOGRAPHIC;
    }
    
    /**
     * Check if this rule type supports caching
     * @return true if supports caching
     */
    public boolean supportsCaching() {
        return this == PATH_BASED || 
               this == HEADER_BASED || 
               this == QUERY_BASED || 
               this == USER_BASED || 
               this == DEVICE_BASED || 
               this == VERSION_BASED;
    }
    
    /**
     * Check if this rule type is deterministic
     * @return true if deterministic
     */
    public boolean isDeterministic() {
        return this == PATH_BASED || 
               this == HEADER_BASED || 
               this == QUERY_BASED || 
               this == USER_BASED || 
               this == DEVICE_BASED || 
               this == VERSION_BASED || 
               this == GEOGRAPHIC;
    }
    
    /**
     * Check if this rule type requires machine learning
     * @return true if requires ML
     */
    public boolean requiresMachineLearning() {
        return this == PERFORMANCE_BASED || 
               this == LOAD_BASED || 
               this == AB_TESTING;
    }
    
    /**
     * Get the default rule type
     * @return default rule type
     */
    public static RoutingRuleType getDefault() {
        return PATH_BASED;
    }
}
