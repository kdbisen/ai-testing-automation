package com.iot.platform.router.model;

/**
 * Rule Status Enumeration
 * 
 * Represents the different states a routing rule can be in.
 */
public enum RuleStatus {
    
    /**
     * Rule is active and being used
     */
    ACTIVE("Active", "Rule is active and being used"),
    
    /**
     * Rule is inactive and not being used
     */
    INACTIVE("Inactive", "Rule is inactive and not being used"),
    
    /**
     * Rule is in testing phase
     */
    TESTING("Testing", "Rule is in testing phase"),
    
    /**
     * Rule is deprecated
     */
    DEPRECATED("Deprecated", "Rule is deprecated"),
    
    /**
     * Rule is deleted
     */
    DELETED("Deleted", "Rule is deleted"),
    
    /**
     * Rule is suspended
     */
    SUSPENDED("Suspended", "Rule is suspended"),
    
    /**
     * Rule is in maintenance
     */
    MAINTENANCE("Maintenance", "Rule is in maintenance");
    
    private final String displayName;
    private final String description;
    
    RuleStatus(String displayName, String description) {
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
     * Check if the rule is active
     * @return true if active
     */
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    /**
     * Check if the rule is inactive
     * @return true if inactive
     */
    public boolean isInactive() {
        return this == INACTIVE;
    }
    
    /**
     * Check if the rule is in testing
     * @return true if in testing
     */
    public boolean isTesting() {
        return this == TESTING;
    }
    
    /**
     * Check if the rule is deprecated
     * @return true if deprecated
     */
    public boolean isDeprecated() {
        return this == DEPRECATED;
    }
    
    /**
     * Check if the rule is deleted
     * @return true if deleted
     */
    public boolean isDeleted() {
        return this == DELETED;
    }
    
    /**
     * Check if the rule is suspended
     * @return true if suspended
     */
    public boolean isSuspended() {
        return this == SUSPENDED;
    }
    
    /**
     * Check if the rule is in maintenance
     * @return true if in maintenance
     */
    public boolean isInMaintenance() {
        return this == MAINTENANCE;
    }
    
    /**
     * Check if the rule can be used for routing
     * @return true if can be used
     */
    public boolean canBeUsed() {
        return this == ACTIVE || this == TESTING;
    }
    
    /**
     * Get the default status
     * @return default status
     */
    public static RuleStatus getDefault() {
        return ACTIVE;
    }
}
