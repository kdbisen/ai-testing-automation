package com.iot.platform.router.model;

/**
 * Rule Priority Enumeration
 * 
 * Represents the priority levels for routing rules
 * to determine the order of rule evaluation.
 */
public enum RulePriority {
    
    /**
     * Critical priority - highest precedence
     */
    CRITICAL("Critical", 1, "Highest priority for critical routing rules"),
    
    /**
     * High priority
     */
    HIGH("High", 2, "High priority for important routing rules"),
    
    /**
     * Medium priority - default
     */
    MEDIUM("Medium", 3, "Medium priority for standard routing rules"),
    
    /**
     * Low priority
     */
    LOW("Low", 4, "Low priority for optional routing rules"),
    
    /**
     * Lowest priority
     */
    LOWEST("Lowest", 5, "Lowest priority for fallback routing rules");
    
    private final String displayName;
    private final int value;
    private final String description;
    
    RulePriority(String displayName, int value, String description) {
        this.displayName = displayName;
        this.value = value;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public int getValue() {
        return value;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this priority is higher than another
     * @param other the other priority
     * @return true if higher priority
     */
    public boolean isHigherThan(RulePriority other) {
        return this.value < other.value;
    }
    
    /**
     * Check if this priority is lower than another
     * @param other the other priority
     * @return true if lower priority
     */
    public boolean isLowerThan(RulePriority other) {
        return this.value > other.value;
    }
    
    /**
     * Check if this priority is equal to another
     * @param other the other priority
     * @return true if equal priority
     */
    public boolean isEqualTo(RulePriority other) {
        return this.value == other.value;
    }
    
    /**
     * Get the default priority
     * @return default priority
     */
    public static RulePriority getDefault() {
        return MEDIUM;
    }
}
