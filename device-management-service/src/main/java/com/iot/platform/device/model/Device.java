package com.iot.platform.device.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Device Entity
 * 
 * Represents an IoT device in the platform with all necessary
 * metadata and configuration information.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Entity
@Table(name = "devices", indexes = {
    @Index(name = "idx_device_user_id", columnList = "userId"),
    @Index(name = "idx_device_status", columnList = "status"),
    @Index(name = "idx_device_type", columnList = "deviceType"),
    @Index(name = "idx_device_created_date", columnList = "createdDate")
})
@EntityListeners(AuditingEntityListener.class)
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Device ID is required")
    @Column(unique = true, nullable = false)
    private String deviceId;

    @NotBlank(message = "Device name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @NotNull(message = "Device type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType deviceType;

    @NotNull(message = "Device status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceStatus status = DeviceStatus.OFFLINE;

    @NotBlank(message = "User ID is required")
    @Column(nullable = false)
    private String userId;

    @Column(length = 100)
    private String manufacturer;

    @Column(length = 100)
    private String model;

    @Column(length = 50)
    private String firmwareVersion;

    @Column(length = 50)
    private String hardwareVersion;

    @Column(length = 100)
    private String location;

    @Column(length = 50)
    private String timezone;

    @Column(length = 1000)
    private String configuration;

    @Column(length = 1000)
    private String metadata;

    @Column(length = 100)
    private String ipAddress;

    @Column(length = 50)
    private String macAddress;

    @Column(length = 50)
    private String serialNumber;

    private LocalDateTime lastHeartbeat;

    private LocalDateTime lastDataReceived;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime lastModifiedDate;

    // Constructors
    public Device() {}

    public Device(String deviceId, String name, DeviceType deviceType, String userId) {
        this.deviceId = deviceId;
        this.name = name;
        this.deviceType = deviceType;
        this.userId = userId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getFirmwareVersion() {
        return firmwareVersion;
    }

    public void setFirmwareVersion(String firmwareVersion) {
        this.firmwareVersion = firmwareVersion;
    }

    public String getHardwareVersion() {
        return hardwareVersion;
    }

    public void setHardwareVersion(String hardwareVersion) {
        this.hardwareVersion = hardwareVersion;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getConfiguration() {
        return configuration;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }

    public LocalDateTime getLastDataReceived() {
        return lastDataReceived;
    }

    public void setLastDataReceived(LocalDateTime lastDataReceived) {
        this.lastDataReceived = lastDataReceived;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }

    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    // Utility methods
    public boolean isOnline() {
        return status == DeviceStatus.ONLINE;
    }

    public boolean isOffline() {
        return status == DeviceStatus.OFFLINE;
    }

    public void markOnline() {
        this.status = DeviceStatus.ONLINE;
        this.lastHeartbeat = LocalDateTime.now();
    }

    public void markOffline() {
        this.status = DeviceStatus.OFFLINE;
    }

    // Equals and HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Device device = (Device) o;
        return Objects.equals(id, device.id) && Objects.equals(deviceId, device.deviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, deviceId);
    }

    @Override
    public String toString() {
        return "Device{" +
                "id=" + id +
                ", deviceId='" + deviceId + '\'' +
                ", name='" + name + '\'' +
                ", deviceType=" + deviceType +
                ", status=" + status +
                ", userId='" + userId + '\'' +
                ", createdDate=" + createdDate +
                '}';
    }
}
