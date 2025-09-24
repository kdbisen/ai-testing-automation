package com.iot.platform.messagequeue.model;

/**
 * Message Priority Enumeration
 * 
 * Represents the priority levels for messages in the queue system.
 * Higher priority messages are processed before lower priority ones.
 */
public enum MessagePriority {
    
    /**
     * Critical priority - highest priority
     * Used for emergency alerts, system failures, etc.
     */
    CRITICAL(1, "Critical"),
    
    /**
     * High priority
     * Used for important business events, user actions, etc.
     */
    HIGH(2, "High"),
    
    /**
     * Normal priority - default priority
     * Used for regular business operations
     */
    NORMAL(3, "Normal"),
    
    /**
     * Low priority
     * Used for background tasks, batch operations, etc.
     */
    LOW(4, "Low"),
    
    /**
     * Very low priority - lowest priority
     * Used for non-critical background tasks
     */
    VERY_LOW(5, "Very Low");
    
    private final int level;
    private final String displayName;
    
    MessagePriority(int level, String displayName) {
        this.level = level;
        this.displayName = displayName;
    }
    
    public int getLevel() {
        return level;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if this priority is higher than the given priority
     * @param other the priority to compare with
     * @return true if this priority is higher
     */
    public boolean isHigherThan(MessagePriority other) {
        return this.level < other.level;
    }
    
    /**
     * Check if this priority is lower than the given priority
     * @param other the priority to compare with
     * @return true if this priority is lower
     */
    public boolean isLowerThan(MessagePriority other) {
        return this.level > other.level;
    }
    
    /**
     * Get the priority by level
     * @param level the priority level
     * @return the corresponding priority
     */
    public static MessagePriority fromLevel(int level) {
        for (MessagePriority priority : values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Invalid priority level: " + level);
    }
}
