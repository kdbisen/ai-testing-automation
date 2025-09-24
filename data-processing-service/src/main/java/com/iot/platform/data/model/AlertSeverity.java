package com.iot.platform.data.model;

/**
 * Alert Severity Enumeration
 * 
 * Defines the severity levels for data alerts.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public enum AlertSeverity {
    LOW("Low", "Low priority alert"),
    MEDIUM("Medium", "Medium priority alert"),
    HIGH("High", "High priority alert"),
    CRITICAL("Critical", "Critical priority alert requiring immediate attention");

    private final String displayName;
    private final String description;

    AlertSeverity(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
