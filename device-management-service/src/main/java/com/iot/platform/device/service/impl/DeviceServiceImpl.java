package com.iot.platform.device.service.impl;

import com.iot.platform.device.model.Device;
import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.model.DeviceType;
import com.iot.platform.device.repository.DeviceRepository;
import com.iot.platform.device.service.DeviceService;
import com.iot.platform.device.service.DeviceStatistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Device Service Implementation
 * 
 * Implements the business logic for device management operations.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Service
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceServiceImpl.class);

    @Autowired
    private DeviceRepository deviceRepository;

    @Override
    public Device registerDevice(Device device) {
        logger.info("Registering new device: {}", device.getDeviceId());
        
        if (deviceExists(device.getDeviceId())) {
            throw new IllegalArgumentException("Device with ID " + device.getDeviceId() + " already exists");
        }

        device.setStatus(DeviceStatus.OFFLINE);
        device.setCreatedDate(LocalDateTime.now());
        device.setLastModifiedDate(LocalDateTime.now());

        Device savedDevice = deviceRepository.save(device);
        logger.info("Device registered successfully: {}", savedDevice.getDeviceId());
        
        return savedDevice;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "devices", key = "#id")
    public Optional<Device> getDeviceById(Long id) {
        logger.debug("Fetching device by ID: {}", id);
        return deviceRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "devices", key = "#deviceId")
    public Optional<Device> getDeviceByDeviceId(String deviceId) {
        logger.debug("Fetching device by device ID: {}", deviceId);
        return deviceRepository.findByDeviceId(deviceId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "userDevices", key = "#userId")
    public List<Device> getDevicesByUserId(String userId) {
        logger.debug("Fetching devices for user: {}", userId);
        return deviceRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Device> getDevicesByUserId(String userId, Pageable pageable) {
        logger.debug("Fetching devices for user: {} with pagination", userId);
        return deviceRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getAllDevices() {
        logger.debug("Fetching all devices");
        return deviceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Device> getAllDevices(Pageable pageable) {
        logger.debug("Fetching all devices with pagination");
        return deviceRepository.findAll(pageable);
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public Device updateDevice(Long id, Device deviceDetails) {
        logger.info("Updating device: {}", id);
        
        Device device = deviceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Device not found with id: " + id));

        // Update fields
        if (deviceDetails.getName() != null) {
            device.setName(deviceDetails.getName());
        }
        if (deviceDetails.getDescription() != null) {
            device.setDescription(deviceDetails.getDescription());
        }
        if (deviceDetails.getDeviceType() != null) {
            device.setDeviceType(deviceDetails.getDeviceType());
        }
        if (deviceDetails.getManufacturer() != null) {
            device.setManufacturer(deviceDetails.getManufacturer());
        }
        if (deviceDetails.getModel() != null) {
            device.setModel(deviceDetails.getModel());
        }
        if (deviceDetails.getLocation() != null) {
            device.setLocation(deviceDetails.getLocation());
        }
        if (deviceDetails.getConfiguration() != null) {
            device.setConfiguration(deviceDetails.getConfiguration());
        }
        if (deviceDetails.getMetadata() != null) {
            device.setMetadata(deviceDetails.getMetadata());
        }

        device.setLastModifiedDate(LocalDateTime.now());

        Device updatedDevice = deviceRepository.save(device);
        logger.info("Device updated successfully: {}", updatedDevice.getDeviceId());
        
        return updatedDevice;
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public Device updateDeviceStatus(String deviceId, DeviceStatus status) {
        logger.info("Updating device status: {} to {}", deviceId, status);
        
        Device device = deviceRepository.findByDeviceId(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found with device ID: " + deviceId));

        device.setStatus(status);
        device.setLastModifiedDate(LocalDateTime.now());

        Device updatedDevice = deviceRepository.save(device);
        logger.info("Device status updated successfully: {} to {}", deviceId, status);
        
        return updatedDevice;
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public Device updateDeviceHeartbeat(String deviceId) {
        logger.debug("Updating device heartbeat: {}", deviceId);
        
        Device device = deviceRepository.findByDeviceId(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found with device ID: " + deviceId));

        device.setLastHeartbeat(LocalDateTime.now());
        device.setLastDataReceived(LocalDateTime.now());
        
        // If device was offline, mark it as online
        if (device.getStatus() == DeviceStatus.OFFLINE) {
            device.setStatus(DeviceStatus.ONLINE);
        }

        device.setLastModifiedDate(LocalDateTime.now());

        Device updatedDevice = deviceRepository.save(device);
        logger.debug("Device heartbeat updated successfully: {}", deviceId);
        
        return updatedDevice;
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public void deleteDevice(Long id) {
        logger.info("Deleting device: {}", id);
        
        if (!deviceRepository.existsById(id)) {
            throw new IllegalArgumentException("Device not found with id: " + id);
        }

        deviceRepository.deleteById(id);
        logger.info("Device deleted successfully: {}", id);
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public void deleteDeviceByDeviceId(String deviceId) {
        logger.info("Deleting device by device ID: {}", deviceId);
        
        Device device = deviceRepository.findByDeviceId(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found with device ID: " + deviceId));

        deviceRepository.delete(device);
        logger.info("Device deleted successfully: {}", deviceId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Device> searchDevices(String userId, DeviceStatus status, DeviceType deviceType, 
                                     String location, Pageable pageable) {
        logger.debug("Searching devices with criteria - userId: {}, status: {}, deviceType: {}, location: {}", 
                    userId, status, deviceType, location);
        return deviceRepository.findDevicesByCriteria(userId, status, deviceType, location, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesByStatus(DeviceStatus status) {
        logger.debug("Fetching devices by status: {}", status);
        return deviceRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesByDeviceType(DeviceType deviceType) {
        logger.debug("Fetching devices by device type: {}", deviceType);
        return deviceRepository.findByDeviceType(deviceType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getOfflineDevices() {
        logger.debug("Fetching offline devices");
        return deviceRepository.findByStatus(DeviceStatus.OFFLINE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesWithStaleHeartbeat(LocalDateTime threshold) {
        logger.debug("Fetching devices with stale heartbeat before: {}", threshold);
        return deviceRepository.findDevicesWithStaleHeartbeat(threshold);
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public void markStaleDevicesAsOffline() {
        logger.info("Marking stale devices as offline");
        
        LocalDateTime threshold = LocalDateTime.now().minus(5, ChronoUnit.MINUTES);
        List<Device> staleDevices = deviceRepository.findDevicesWithStaleHeartbeat(threshold);
        
        for (Device device : staleDevices) {
            if (device.getStatus() == DeviceStatus.ONLINE) {
                device.setStatus(DeviceStatus.OFFLINE);
                device.setLastModifiedDate(LocalDateTime.now());
                deviceRepository.save(device);
                logger.debug("Marked device as offline: {}", device.getDeviceId());
            }
        }
        
        logger.info("Marked {} devices as offline", staleDevices.size());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "deviceStatistics", key = "'all'")
    public DeviceStatistics getDeviceStatistics() {
        logger.debug("Fetching device statistics");
        
        long totalDevices = deviceRepository.count();
        Map<DeviceStatus, Long> devicesByStatus = deviceRepository.findAll().stream()
            .collect(Collectors.groupingBy(Device::getStatus, Collectors.counting()));
        Map<DeviceType, Long> devicesByType = deviceRepository.findAll().stream()
            .collect(Collectors.groupingBy(Device::getDeviceType, Collectors.counting()));

        DeviceStatistics statistics = new DeviceStatistics(totalDevices, devicesByStatus, devicesByType);
        
        // Calculate additional statistics
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime startOfWeek = now.minusWeeks(1);
        LocalDateTime startOfMonth = now.minusMonths(1);

        statistics.setDevicesCreatedToday(deviceRepository.findDevicesCreatedBetween(startOfDay, now).size());
        statistics.setDevicesCreatedThisWeek(deviceRepository.findDevicesCreatedBetween(startOfWeek, now).size());
        statistics.setDevicesCreatedThisMonth(deviceRepository.findDevicesCreatedBetween(startOfMonth, now).size());

        return statistics;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "deviceStatistics", key = "#userId")
    public DeviceStatistics getDeviceStatisticsByUserId(String userId) {
        logger.debug("Fetching device statistics for user: {}", userId);
        
        List<Device> userDevices = deviceRepository.findByUserId(userId);
        long totalDevices = userDevices.size();
        
        Map<DeviceStatus, Long> devicesByStatus = userDevices.stream()
            .collect(Collectors.groupingBy(Device::getStatus, Collectors.counting()));
        Map<DeviceType, Long> devicesByType = userDevices.stream()
            .collect(Collectors.groupingBy(Device::getDeviceType, Collectors.counting()));

        return new DeviceStatistics(totalDevices, devicesByStatus, devicesByType);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean deviceExists(String deviceId) {
        return deviceRepository.existsByDeviceId(deviceId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesNeedingFirmwareUpdate(String latestVersion) {
        logger.debug("Fetching devices needing firmware update to version: {}", latestVersion);
        return deviceRepository.findDevicesNeedingFirmwareUpdate(latestVersion);
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public Device updateDeviceFirmware(String deviceId, String firmwareVersion) {
        logger.info("Updating device firmware: {} to version {}", deviceId, firmwareVersion);
        
        Device device = deviceRepository.findByDeviceId(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found with device ID: " + deviceId));

        device.setFirmwareVersion(firmwareVersion);
        device.setLastModifiedDate(LocalDateTime.now());

        Device updatedDevice = deviceRepository.save(device);
        logger.info("Device firmware updated successfully: {} to version {}", deviceId, firmwareVersion);
        
        return updatedDevice;
    }

    @Override
    @CacheEvict(value = {"devices", "userDevices"}, allEntries = true)
    public void bulkUpdateDeviceStatus(List<String> deviceIds, DeviceStatus status) {
        logger.info("Bulk updating device status for {} devices to {}", deviceIds.size(), status);
        
        for (String deviceId : deviceIds) {
            try {
                updateDeviceStatus(deviceId, status);
            } catch (Exception e) {
                logger.warn("Failed to update device status for device ID: {}", deviceId, e);
            }
        }
        
        logger.info("Bulk device status update completed");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesCreatedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        logger.debug("Fetching devices created between {} and {}", startDate, endDate);
        return deviceRepository.findDevicesCreatedBetween(startDate, endDate);
    }
}
