package com.iot.platform.device.model;

/**
 * Device Status Enumeration
 * 
 * Defines the different states a device can be in within the platform.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public enum DeviceStatus {
    ONLINE("Online", "Device is connected and operational"),
    OFFLINE("Offline", "Device is disconnected or not responding"),
    MAINTENANCE("Maintenance", "Device is in maintenance mode"),
    ERROR("Error", "Device has encountered an error"),
    UPDATING("Updating", "Device firmware is being updated"),
    CONFIGURING("Configuring", "Device is being configured"),
    SUSPENDED("Suspended", "Device is suspended by administrator"),
    PENDING("Pending", "Device registration is pending approval");

    private final String displayName;
    private final String description;

    DeviceStatus(String displayName, String description) {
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
