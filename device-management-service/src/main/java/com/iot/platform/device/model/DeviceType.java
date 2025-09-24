package com.iot.platform.device.model;

/**
 * Device Type Enumeration
 * 
 * Defines the different types of IoT devices supported by the platform.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public enum DeviceType {
    SENSOR("Sensor", "Environmental and measurement sensors"),
    ACTUATOR("Actuator", "Devices that perform physical actions"),
    GATEWAY("Gateway", "Communication gateway devices"),
    CAMERA("Camera", "Video and image capture devices"),
    SMART_METER("Smart Meter", "Energy and utility metering devices"),
    VEHICLE("Vehicle", "Connected vehicles and transportation"),
    WEARABLE("Wearable", "Personal wearable devices"),
    INDUSTRIAL("Industrial", "Industrial automation devices"),
    HOME_AUTOMATION("Home Automation", "Smart home devices"),
    HEALTHCARE("Healthcare", "Medical and health monitoring devices"),
    AGRICULTURE("Agriculture", "Agricultural monitoring devices"),
    OTHER("Other", "Other types of IoT devices");

    private final String displayName;
    private final String description;

    DeviceType(String displayName, String description) {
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
