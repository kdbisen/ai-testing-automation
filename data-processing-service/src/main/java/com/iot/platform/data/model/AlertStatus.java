package com.iot.platform.data.model;

/**
 * Alert Status Enumeration
 * 
 * Defines the different states an alert can be in.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public enum AlertStatus {
    ACTIVE("Active", "Alert is active and requires attention"),
    ACKNOWLEDGED("Acknowledged", "Alert has been acknowledged but not resolved"),
    RESOLVED("Resolved", "Alert has been resolved"),
    SUPPRESSED("Suppressed", "Alert has been suppressed"),
    EXPIRED("Expired", "Alert has expired");

    private final String displayName;
    private final String description;

    AlertStatus(String displayName, String description) {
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
