package com.iot.platform.device.service;

import com.iot.platform.device.model.Device;
import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.model.DeviceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Device Service Interface
 * 
 * Defines the business logic operations for device management.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public interface DeviceService {

    /**
     * Register a new device
     */
    Device registerDevice(Device device);

    /**
     * Get device by ID
     */
    Optional<Device> getDeviceById(Long id);

    /**
     * Get device by device ID
     */
    Optional<Device> getDeviceByDeviceId(String deviceId);

    /**
     * Get all devices for a user
     */
    List<Device> getDevicesByUserId(String userId);

    /**
     * Get devices for a user with pagination
     */
    Page<Device> getDevicesByUserId(String userId, Pageable pageable);

    /**
     * Get all devices
     */
    List<Device> getAllDevices();

    /**
     * Get devices with pagination
     */
    Page<Device> getAllDevices(Pageable pageable);

    /**
     * Update device information
     */
    Device updateDevice(Long id, Device deviceDetails);

    /**
     * Update device status
     */
    Device updateDeviceStatus(String deviceId, DeviceStatus status);

    /**
     * Update device heartbeat
     */
    Device updateDeviceHeartbeat(String deviceId);

    /**
     * Delete device
     */
    void deleteDevice(Long id);

    /**
     * Delete device by device ID
     */
    void deleteDeviceByDeviceId(String deviceId);

    /**
     * Search devices by criteria
     */
    Page<Device> searchDevices(String userId, DeviceStatus status, DeviceType deviceType, 
                              String location, Pageable pageable);

    /**
     * Get devices by status
     */
    List<Device> getDevicesByStatus(DeviceStatus status);

    /**
     * Get devices by device type
     */
    List<Device> getDevicesByDeviceType(DeviceType deviceType);

    /**
     * Get offline devices
     */
    List<Device> getOfflineDevices();

    /**
     * Get devices with stale heartbeat
     */
    List<Device> getDevicesWithStaleHeartbeat(LocalDateTime threshold);

    /**
     * Mark devices as offline if heartbeat is stale
     */
    void markStaleDevicesAsOffline();

    /**
     * Get device statistics
     */
    DeviceStatistics getDeviceStatistics();

    /**
     * Get device statistics for a user
     */
    DeviceStatistics getDeviceStatisticsByUserId(String userId);

    /**
     * Check if device exists
     */
    boolean deviceExists(String deviceId);

    /**
     * Get devices needing firmware update
     */
    List<Device> getDevicesNeedingFirmwareUpdate(String latestVersion);

    /**
     * Update device firmware version
     */
    Device updateDeviceFirmware(String deviceId, String firmwareVersion);

    /**
     * Bulk update device status
     */
    void bulkUpdateDeviceStatus(List<String> deviceIds, DeviceStatus status);

    /**
     * Get devices created between dates
     */
    List<Device> getDevicesCreatedBetween(LocalDateTime startDate, LocalDateTime endDate);
}
