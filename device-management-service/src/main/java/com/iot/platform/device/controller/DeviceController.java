package com.iot.platform.device.controller;

import com.iot.platform.device.model.Device;
import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.model.DeviceType;
import com.iot.platform.device.service.DeviceService;
import com.iot.platform.device.service.DeviceStatistics;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Device Management REST Controller
 * 
 * Provides REST endpoints for device management operations.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/devices")
@Tag(name = "Device Management", description = "Device management operations")
public class DeviceController {

    private static final Logger logger = LoggerFactory.getLogger(DeviceController.class);

    @Autowired
    private DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Register a new device", description = "Register a new IoT device in the platform")
    public ResponseEntity<Device> registerDevice(@Valid @RequestBody Device device) {
        logger.info("Received request to register device: {}", device.getDeviceId());
        
        try {
            Device registeredDevice = deviceService.registerDevice(device);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredDevice);
        } catch (IllegalArgumentException e) {
            logger.warn("Device registration failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device registration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get device by ID", description = "Retrieve a device by its internal ID")
    public ResponseEntity<Device> getDeviceById(@PathVariable Long id) {
        logger.debug("Received request to get device by ID: {}", id);
        
        Optional<Device> device = deviceService.getDeviceById(id);
        return device.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/device-id/{deviceId}")
    @Operation(summary = "Get device by device ID", description = "Retrieve a device by its unique device ID")
    public ResponseEntity<Device> getDeviceByDeviceId(@PathVariable String deviceId) {
        logger.debug("Received request to get device by device ID: {}", deviceId);
        
        Optional<Device> device = deviceService.getDeviceByDeviceId(deviceId);
        return device.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Get all devices", description = "Retrieve all devices with optional pagination")
    public ResponseEntity<Page<Device>> getAllDevices(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "User ID to filter devices") @RequestParam(required = false) String userId,
            @Parameter(description = "Device status to filter") @RequestParam(required = false) DeviceStatus status,
            @Parameter(description = "Device type to filter") @RequestParam(required = false) DeviceType deviceType,
            @Parameter(description = "Location to filter") @RequestParam(required = false) String location) {
        
        logger.debug("Received request to get devices with filters - userId: {}, status: {}, deviceType: {}, location: {}", 
                    userId, status, deviceType, location);
        
        Page<Device> devices;
        if (userId != null || status != null || deviceType != null || location != null) {
            devices = deviceService.searchDevices(userId, status, deviceType, location, pageable);
        } else {
            devices = deviceService.getAllDevices(pageable);
        }
        
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get devices by user ID", description = "Retrieve all devices for a specific user")
    public ResponseEntity<List<Device>> getDevicesByUserId(@PathVariable String userId) {
        logger.debug("Received request to get devices for user: {}", userId);
        
        List<Device> devices = deviceService.getDevicesByUserId(userId);
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/user/{userId}/paginated")
    @Operation(summary = "Get devices by user ID with pagination", description = "Retrieve devices for a specific user with pagination")
    public ResponseEntity<Page<Device>> getDevicesByUserIdPaginated(
            @PathVariable String userId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        logger.debug("Received request to get devices for user: {} with pagination", userId);
        
        Page<Device> devices = deviceService.getDevicesByUserId(userId, pageable);
        return ResponseEntity.ok(devices);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update device", description = "Update device information")
    public ResponseEntity<Device> updateDevice(@PathVariable Long id, @Valid @RequestBody Device deviceDetails) {
        logger.info("Received request to update device: {}", id);
        
        try {
            Device updatedDevice = deviceService.updateDevice(id, deviceDetails);
            return ResponseEntity.ok(updatedDevice);
        } catch (IllegalArgumentException e) {
            logger.warn("Device update failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping("/{deviceId}/status")
    @Operation(summary = "Update device status", description = "Update the status of a device")
    public ResponseEntity<Device> updateDeviceStatus(@PathVariable String deviceId, @RequestBody DeviceStatus status) {
        logger.info("Received request to update device status: {} to {}", deviceId, status);
        
        try {
            Device updatedDevice = deviceService.updateDeviceStatus(deviceId, status);
            return ResponseEntity.ok(updatedDevice);
        } catch (IllegalArgumentException e) {
            logger.warn("Device status update failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device status update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{deviceId}/heartbeat")
    @Operation(summary = "Update device heartbeat", description = "Update the last heartbeat timestamp for a device")
    public ResponseEntity<Device> updateDeviceHeartbeat(@PathVariable String deviceId) {
        logger.debug("Received heartbeat from device: {}", deviceId);
        
        try {
            Device updatedDevice = deviceService.updateDeviceHeartbeat(deviceId);
            return ResponseEntity.ok(updatedDevice);
        } catch (IllegalArgumentException e) {
            logger.warn("Device heartbeat update failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device heartbeat update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete device", description = "Delete a device by its internal ID")
    public ResponseEntity<Void> deleteDevice(@PathVariable Long id) {
        logger.info("Received request to delete device: {}", id);
        
        try {
            deviceService.deleteDevice(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.warn("Device deletion failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device deletion", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/device-id/{deviceId}")
    @Operation(summary = "Delete device by device ID", description = "Delete a device by its unique device ID")
    public ResponseEntity<Void> deleteDeviceByDeviceId(@PathVariable String deviceId) {
        logger.info("Received request to delete device by device ID: {}", deviceId);
        
        try {
            deviceService.deleteDeviceByDeviceId(deviceId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.warn("Device deletion failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device deletion", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get devices by status", description = "Retrieve all devices with a specific status")
    public ResponseEntity<List<Device>> getDevicesByStatus(@PathVariable DeviceStatus status) {
        logger.debug("Received request to get devices by status: {}", status);
        
        List<Device> devices = deviceService.getDevicesByStatus(status);
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/type/{deviceType}")
    @Operation(summary = "Get devices by device type", description = "Retrieve all devices of a specific type")
    public ResponseEntity<List<Device>> getDevicesByDeviceType(@PathVariable DeviceType deviceType) {
        logger.debug("Received request to get devices by device type: {}", deviceType);
        
        List<Device> devices = deviceService.getDevicesByDeviceType(deviceType);
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/offline")
    @Operation(summary = "Get offline devices", description = "Retrieve all offline devices")
    public ResponseEntity<List<Device>> getOfflineDevices() {
        logger.debug("Received request to get offline devices");
        
        List<Device> devices = deviceService.getOfflineDevices();
        return ResponseEntity.ok(devices);
    }

    @PostMapping("/mark-stale-offline")
    @Operation(summary = "Mark stale devices as offline", description = "Mark devices with stale heartbeat as offline")
    public ResponseEntity<Void> markStaleDevicesAsOffline() {
        logger.info("Received request to mark stale devices as offline");
        
        try {
            deviceService.markStaleDevicesAsOffline();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Unexpected error during stale device marking", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get device statistics", description = "Retrieve overall device statistics")
    public ResponseEntity<DeviceStatistics> getDeviceStatistics() {
        logger.debug("Received request to get device statistics");
        
        DeviceStatistics statistics = deviceService.getDeviceStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/statistics/user/{userId}")
    @Operation(summary = "Get device statistics by user", description = "Retrieve device statistics for a specific user")
    public ResponseEntity<DeviceStatistics> getDeviceStatisticsByUserId(@PathVariable String userId) {
        logger.debug("Received request to get device statistics for user: {}", userId);
        
        DeviceStatistics statistics = deviceService.getDeviceStatisticsByUserId(userId);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/firmware-update/{latestVersion}")
    @Operation(summary = "Get devices needing firmware update", description = "Retrieve devices that need firmware update")
    public ResponseEntity<List<Device>> getDevicesNeedingFirmwareUpdate(@PathVariable String latestVersion) {
        logger.debug("Received request to get devices needing firmware update to version: {}", latestVersion);
        
        List<Device> devices = deviceService.getDevicesNeedingFirmwareUpdate(latestVersion);
        return ResponseEntity.ok(devices);
    }

    @PatchMapping("/{deviceId}/firmware")
    @Operation(summary = "Update device firmware", description = "Update the firmware version of a device")
    public ResponseEntity<Device> updateDeviceFirmware(@PathVariable String deviceId, @RequestBody String firmwareVersion) {
        logger.info("Received request to update device firmware: {} to version {}", deviceId, firmwareVersion);
        
        try {
            Device updatedDevice = deviceService.updateDeviceFirmware(deviceId, firmwareVersion);
            return ResponseEntity.ok(updatedDevice);
        } catch (IllegalArgumentException e) {
            logger.warn("Device firmware update failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Unexpected error during device firmware update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/bulk-status-update")
    @Operation(summary = "Bulk update device status", description = "Update status for multiple devices")
    public ResponseEntity<Void> bulkUpdateDeviceStatus(
            @RequestBody List<String> deviceIds,
            @RequestParam DeviceStatus status) {
        
        logger.info("Received request to bulk update device status for {} devices to {}", deviceIds.size(), status);
        
        try {
            deviceService.bulkUpdateDeviceStatus(deviceIds, status);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Unexpected error during bulk device status update", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/exists/{deviceId}")
    @Operation(summary = "Check if device exists", description = "Check if a device with the given device ID exists")
    public ResponseEntity<Boolean> deviceExists(@PathVariable String deviceId) {
        logger.debug("Received request to check if device exists: {}", deviceId);
        
        boolean exists = deviceService.deviceExists(deviceId);
        return ResponseEntity.ok(exists);
    }
}
