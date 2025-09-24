package com.iot.platform.data.eventsourcing;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Device Event Base Class
 * 
 * Implements Event Sourcing pattern for device state management.
 * Events represent state changes and can be replayed to reconstruct state.
 * 
 * Event Sourcing Benefits:
 * - Complete audit trail of all changes
 * - Ability to replay events to reconstruct state
 * - Temporal queries (state at any point in time)
 * - Debugging and troubleshooting
 * - Event-driven architecture integration
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "eventType"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = DeviceRegisteredEvent.class, name = "DeviceRegistered"),
    @JsonSubTypes.Type(value = DeviceActivatedEvent.class, name = "DeviceActivated"),
    @JsonSubTypes.Type(value = DeviceDeactivatedEvent.class, name = "DeviceDeactivated"),
    @JsonSubTypes.Type(value = DeviceDataReceivedEvent.class, name = "DeviceDataReceived"),
    @JsonSubTypes.Type(value = DeviceConfigurationChangedEvent.class, name = "DeviceConfigurationChanged"),
    @JsonSubTypes.Type(value = DeviceFirmwareUpdatedEvent.class, name = "DeviceFirmwareUpdated"),
    @JsonSubTypes.Type(value = DeviceLocationChangedEvent.class, name = "DeviceLocationChanged"),
    @JsonSubTypes.Type(value = DeviceAlertTriggeredEvent.class, name = "DeviceAlertTriggered")
})
public abstract class DeviceEvent {
    
    private final String eventId;
    private final String deviceId;
    private final String userId;
    private final LocalDateTime timestamp;
    private final long version;
    private final String eventType;

    protected DeviceEvent(String deviceId, String userId, long version, String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.deviceId = deviceId;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
        this.version = version;
        this.eventType = eventType;
    }

    // Getters
    public String getEventId() {
        return eventId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public long getVersion() {
        return version;
    }

    public String getEventType() {
        return eventType;
    }

    @Override
    public String toString() {
        return String.format("%s{eventId='%s', deviceId='%s', userId='%s', timestamp=%s, version=%d}",
                getClass().getSimpleName(), eventId, deviceId, userId, timestamp, version);
    }
}

/**
 * Device Registered Event
 */
class DeviceRegisteredEvent extends DeviceEvent {
    private final String deviceName;
    private final String deviceType;
    private final String manufacturer;
    private final String model;

    public DeviceRegisteredEvent(String deviceId, String userId, long version, 
                                String deviceName, String deviceType, String manufacturer, String model) {
        super(deviceId, userId, version, "DeviceRegistered");
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.manufacturer = manufacturer;
        this.model = model;
    }

    public String getDeviceName() { return deviceName; }
    public String getDeviceType() { return deviceType; }
    public String getManufacturer() { return manufacturer; }
    public String getModel() { return model; }
}

/**
 * Device Activated Event
 */
class DeviceActivatedEvent extends DeviceEvent {
    private final String activationReason;

    public DeviceActivatedEvent(String deviceId, String userId, long version, String activationReason) {
        super(deviceId, userId, version, "DeviceActivated");
        this.activationReason = activationReason;
    }

    public String getActivationReason() { return activationReason; }
}

/**
 * Device Deactivated Event
 */
class DeviceDeactivatedEvent extends DeviceEvent {
    private final String deactivationReason;

    public DeviceDeactivatedEvent(String deviceId, String userId, long version, String deactivationReason) {
        super(deviceId, userId, version, "DeviceDeactivated");
        this.deactivationReason = deactivationReason;
    }

    public String getDeactivationReason() { return deactivationReason; }
}

/**
 * Device Data Received Event
 */
class DeviceDataReceivedEvent extends DeviceEvent {
    private final String sensorType;
    private final String value;
    private final String unit;
    private final String quality;

    public DeviceDataReceivedEvent(String deviceId, String userId, long version, 
                                  String sensorType, String value, String unit, String quality) {
        super(deviceId, userId, version, "DeviceDataReceived");
        this.sensorType = sensorType;
        this.value = value;
        this.unit = unit;
        this.quality = quality;
    }

    public String getSensorType() { return sensorType; }
    public String getValue() { return value; }
    public String getUnit() { return unit; }
    public String getQuality() { return quality; }
}

/**
 * Device Configuration Changed Event
 */
class DeviceConfigurationChangedEvent extends DeviceEvent {
    private final String configuration;
    private final String changedBy;

    public DeviceConfigurationChangedEvent(String deviceId, String userId, long version, 
                                          String configuration, String changedBy) {
        super(deviceId, userId, version, "DeviceConfigurationChanged");
        this.configuration = configuration;
        this.changedBy = changedBy;
    }

    public String getConfiguration() { return configuration; }
    public String getChangedBy() { return changedBy; }
}

/**
 * Device Firmware Updated Event
 */
class DeviceFirmwareUpdatedEvent extends DeviceEvent {
    private final String oldVersion;
    private final String newVersion;
    private final String updateReason;

    public DeviceFirmwareUpdatedEvent(String deviceId, String userId, long version, 
                                     String oldVersion, String newVersion, String updateReason) {
        super(deviceId, userId, version, "DeviceFirmwareUpdated");
        this.oldVersion = oldVersion;
        this.newVersion = newVersion;
        this.updateReason = updateReason;
    }

    public String getOldVersion() { return oldVersion; }
    public String getNewVersion() { return newVersion; }
    public String getUpdateReason() { return updateReason; }
}

/**
 * Device Location Changed Event
 */
class DeviceLocationChangedEvent extends DeviceEvent {
    private final String oldLocation;
    private final String newLocation;

    public DeviceLocationChangedEvent(String deviceId, String userId, long version, 
                                    String oldLocation, String newLocation) {
        super(deviceId, userId, version, "DeviceLocationChanged");
        this.oldLocation = oldLocation;
        this.newLocation = newLocation;
    }

    public String getOldLocation() { return oldLocation; }
    public String getNewLocation() { return newLocation; }
}

/**
 * Device Alert Triggered Event
 */
class DeviceAlertTriggeredEvent extends DeviceEvent {
    private final String alertType;
    private final String severity;
    private final String message;
    private final String threshold;
    private final String actualValue;

    public DeviceAlertTriggeredEvent(String deviceId, String userId, long version, 
                                   String alertType, String severity, String message, 
                                   String threshold, String actualValue) {
        super(deviceId, userId, version, "DeviceAlertTriggered");
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.threshold = threshold;
        this.actualValue = actualValue;
    }

    public String getAlertType() { return alertType; }
    public String getSeverity() { return severity; }
    public String getMessage() { return message; }
    public String getThreshold() { return threshold; }
    public String getActualValue() { return actualValue; }
}
