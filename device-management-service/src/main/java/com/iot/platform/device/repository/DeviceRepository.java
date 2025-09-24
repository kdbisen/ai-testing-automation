package com.iot.platform.device.repository;

import com.iot.platform.device.model.Device;
import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.model.DeviceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Device Repository
 * 
 * Provides data access methods for Device entities with custom queries
 * for common device management operations.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    /**
     * Find device by unique device ID
     */
    Optional<Device> findByDeviceId(String deviceId);

    /**
     * Find devices by user ID
     */
    List<Device> findByUserId(String userId);

    /**
     * Find devices by user ID with pagination
     */
    Page<Device> findByUserId(String userId, Pageable pageable);

    /**
     * Find devices by status
     */
    List<Device> findByStatus(DeviceStatus status);

    /**
     * Find devices by device type
     */
    List<Device> findByDeviceType(DeviceType deviceType);

    /**
     * Find devices by user ID and status
     */
    List<Device> findByUserIdAndStatus(String userId, DeviceStatus status);

    /**
     * Find devices by user ID and device type
     */
    List<Device> findByUserIdAndDeviceType(String userId, DeviceType deviceType);

    /**
     * Find devices with heartbeat older than specified time
     */
    @Query("SELECT d FROM Device d WHERE d.lastHeartbeat < :threshold OR d.lastHeartbeat IS NULL")
    List<Device> findDevicesWithStaleHeartbeat(@Param("threshold") LocalDateTime threshold);

    /**
     * Find devices by location
     */
    List<Device> findByLocationContainingIgnoreCase(String location);

    /**
     * Find devices by manufacturer
     */
    List<Device> findByManufacturerContainingIgnoreCase(String manufacturer);

    /**
     * Count devices by user ID
     */
    long countByUserId(String userId);

    /**
     * Count devices by status
     */
    long countByStatus(DeviceStatus status);

    /**
     * Count devices by device type
     */
    long countByDeviceType(DeviceType deviceType);

    /**
     * Find devices created between dates
     */
    @Query("SELECT d FROM Device d WHERE d.createdDate BETWEEN :startDate AND :endDate")
    List<Device> findDevicesCreatedBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find devices by multiple criteria
     */
    @Query("SELECT d FROM Device d WHERE " +
           "(:userId IS NULL OR d.userId = :userId) AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:deviceType IS NULL OR d.deviceType = :deviceType) AND " +
           "(:location IS NULL OR LOWER(d.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    Page<Device> findDevicesByCriteria(@Param("userId") String userId,
                                     @Param("status") DeviceStatus status,
                                     @Param("deviceType") DeviceType deviceType,
                                     @Param("location") String location,
                                     Pageable pageable);

    /**
     * Check if device ID exists
     */
    boolean existsByDeviceId(String deviceId);

    /**
     * Find devices that need firmware update
     */
    @Query("SELECT d FROM Device d WHERE d.firmwareVersion != :latestVersion")
    List<Device> findDevicesNeedingFirmwareUpdate(@Param("latestVersion") String latestVersion);

    /**
     * Find devices by MAC address
     */
    Optional<Device> findByMacAddress(String macAddress);

    /**
     * Find devices by IP address
     */
    List<Device> findByIpAddress(String ipAddress);
}
