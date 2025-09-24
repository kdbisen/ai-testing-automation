package com.iot.platform.data.eventsourcing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Device Event Store
 * 
 * Stores and retrieves device events for Event Sourcing pattern.
 * In production, this would be implemented with a proper event store like EventStore,
 * Apache Kafka, or a database optimized for event storage.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class DeviceEventStore {

    private static final Logger logger = LoggerFactory.getLogger(DeviceEventStore.class);

    // In-memory storage for demonstration
    // In production, use persistent storage
    private final Map<String, List<DeviceEvent>> eventStreams = new ConcurrentHashMap<>();
    private final Map<String, Long> deviceVersions = new ConcurrentHashMap<>();

    /**
     * Append event to the event stream
     */
    public void appendEvent(DeviceEvent event) {
        String deviceId = event.getDeviceId();
        
        logger.debug("Appending event: {} for device: {}", event.getEventType(), deviceId);
        
        // Get or create event stream
        List<DeviceEvent> eventStream = eventStreams.computeIfAbsent(deviceId, k -> new ArrayList<>());
        
        // Check version consistency
        long expectedVersion = deviceVersions.getOrDefault(deviceId, 0L);
        if (event.getVersion() != expectedVersion + 1) {
            throw new IllegalStateException(
                String.format("Version mismatch for device %s. Expected: %d, Got: %d", 
                    deviceId, expectedVersion + 1, event.getVersion()));
        }
        
        // Append event
        eventStream.add(event);
        deviceVersions.put(deviceId, event.getVersion());
        
        logger.debug("Event appended successfully. Device: {}, Version: {}", deviceId, event.getVersion());
    }

    /**
     * Get all events for a device
     */
    public List<DeviceEvent> getEvents(String deviceId) {
        List<DeviceEvent> events = eventStreams.getOrDefault(deviceId, Collections.emptyList());
        logger.debug("Retrieved {} events for device: {}", events.size(), deviceId);
        return new ArrayList<>(events);
    }

    /**
     * Get events for a device from a specific version
     */
    public List<DeviceEvent> getEventsFromVersion(String deviceId, long fromVersion) {
        List<DeviceEvent> allEvents = getEvents(deviceId);
        List<DeviceEvent> filteredEvents = allEvents.stream()
            .filter(event -> event.getVersion() >= fromVersion)
            .collect(Collectors.toList());
        
        logger.debug("Retrieved {} events from version {} for device: {}", 
            filteredEvents.size(), fromVersion, deviceId);
        return filteredEvents;
    }

    /**
     * Get events for a device within a time range
     */
    public List<DeviceEvent> getEventsInTimeRange(String deviceId, LocalDateTime from, LocalDateTime to) {
        List<DeviceEvent> allEvents = getEvents(deviceId);
        List<DeviceEvent> filteredEvents = allEvents.stream()
            .filter(event -> !event.getTimestamp().isBefore(from) && !event.getTimestamp().isAfter(to))
            .collect(Collectors.toList());
        
        logger.debug("Retrieved {} events in time range for device: {}", filteredEvents.size(), deviceId);
        return filteredEvents;
    }

    /**
     * Get events by type for a device
     */
    public List<DeviceEvent> getEventsByType(String deviceId, String eventType) {
        List<DeviceEvent> allEvents = getEvents(deviceId);
        List<DeviceEvent> filteredEvents = allEvents.stream()
            .filter(event -> event.getEventType().equals(eventType))
            .collect(Collectors.toList());
        
        logger.debug("Retrieved {} events of type {} for device: {}", 
            filteredEvents.size(), eventType, deviceId);
        return filteredEvents;
    }

    /**
     * Get current version of a device
     */
    public long getCurrentVersion(String deviceId) {
        return deviceVersions.getOrDefault(deviceId, 0L);
    }

    /**
     * Get device state at a specific point in time
     */
    public DeviceState getDeviceStateAtTime(String deviceId, LocalDateTime atTime) {
        List<DeviceEvent> events = getEvents(deviceId);
        List<DeviceEvent> eventsUpToTime = events.stream()
            .filter(event -> !event.getTimestamp().isAfter(atTime))
            .collect(Collectors.toList());
        
        return reconstructState(eventsUpToTime);
    }

    /**
     * Get device state at a specific version
     */
    public DeviceState getDeviceStateAtVersion(String deviceId, long version) {
        List<DeviceEvent> events = getEvents(deviceId);
        List<DeviceEvent> eventsUpToVersion = events.stream()
            .filter(event -> event.getVersion() <= version)
            .collect(Collectors.toList());
        
        return reconstructState(eventsUpToVersion);
    }

    /**
     * Reconstruct device state from events
     */
    private DeviceState reconstructState(List<DeviceEvent> events) {
        DeviceState state = new DeviceState();
        
        for (DeviceEvent event : events) {
            state.apply(event);
        }
        
        return state;
    }

    /**
     * Get all devices with events
     */
    public Set<String> getAllDeviceIds() {
        return new HashSet<>(eventStreams.keySet());
    }

    /**
     * Get event statistics
     */
    public EventStatistics getEventStatistics() {
        long totalEvents = eventStreams.values().stream()
            .mapToLong(List::size)
            .sum();
        
        long totalDevices = eventStreams.size();
        
        Map<String, Long> eventTypeCounts = eventStreams.values().stream()
            .flatMap(List::stream)
            .collect(Collectors.groupingBy(
                DeviceEvent::getEventType,
                Collectors.counting()
            ));
        
        return new EventStatistics(totalEvents, totalDevices, eventTypeCounts);
    }

    /**
     * Device State
     */
    public static class DeviceState {
        private String deviceId;
        private String userId;
        private String deviceName;
        private String deviceType;
        private String status;
        private String manufacturer;
        private String model;
        private String location;
        private String firmwareVersion;
        private long version;
        private LocalDateTime lastUpdated;

        public DeviceState() {
            this.status = "UNKNOWN";
            this.version = 0;
        }

        public void apply(DeviceEvent event) {
            this.deviceId = event.getDeviceId();
            this.userId = event.getUserId();
            this.version = event.getVersion();
            this.lastUpdated = event.getTimestamp();

            switch (event.getEventType()) {
                case "DeviceRegistered":
                    DeviceRegisteredEvent regEvent = (DeviceRegisteredEvent) event;
                    this.deviceName = regEvent.getDeviceName();
                    this.deviceType = regEvent.getDeviceType();
                    this.manufacturer = regEvent.getManufacturer();
                    this.model = regEvent.getModel();
                    this.status = "REGISTERED";
                    break;
                case "DeviceActivated":
                    this.status = "ACTIVE";
                    break;
                case "DeviceDeactivated":
                    this.status = "INACTIVE";
                    break;
                case "DeviceConfigurationChanged":
                    DeviceConfigurationChangedEvent configEvent = (DeviceConfigurationChangedEvent) event;
                    // Apply configuration changes
                    break;
                case "DeviceFirmwareUpdated":
                    DeviceFirmwareUpdatedEvent firmwareEvent = (DeviceFirmwareUpdatedEvent) event;
                    this.firmwareVersion = firmwareEvent.getNewVersion();
                    break;
                case "DeviceLocationChanged":
                    DeviceLocationChangedEvent locationEvent = (DeviceLocationChangedEvent) event;
                    this.location = locationEvent.getNewLocation();
                    break;
            }
        }

        // Getters
        public String getDeviceId() { return deviceId; }
        public String getUserId() { return userId; }
        public String getDeviceName() { return deviceName; }
        public String getDeviceType() { return deviceType; }
        public String getStatus() { return status; }
        public String getManufacturer() { return manufacturer; }
        public String getModel() { return model; }
        public String getLocation() { return location; }
        public String getFirmwareVersion() { return firmwareVersion; }
        public long getVersion() { return version; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
    }

    /**
     * Event Statistics
     */
    public static class EventStatistics {
        private final long totalEvents;
        private final long totalDevices;
        private final Map<String, Long> eventTypeCounts;

        public EventStatistics(long totalEvents, long totalDevices, Map<String, Long> eventTypeCounts) {
            this.totalEvents = totalEvents;
            this.totalDevices = totalDevices;
            this.eventTypeCounts = eventTypeCounts;
        }

        public long getTotalEvents() { return totalEvents; }
        public long getTotalDevices() { return totalDevices; }
        public Map<String, Long> getEventTypeCounts() { return eventTypeCounts; }
    }
}
