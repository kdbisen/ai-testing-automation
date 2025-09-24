package com.iot.platform.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Device Data Entity
 * 
 * Represents sensor data received from IoT devices.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Entity
@Table(name = "device_data", indexes = {
    @Index(name = "idx_device_data_device_id", columnList = "deviceId"),
    @Index(name = "idx_device_data_timestamp", columnList = "timestamp"),
    @Index(name = "idx_device_data_sensor_type", columnList = "sensorType"),
    @Index(name = "idx_device_data_user_id", columnList = "userId")
})
@EntityListeners(AuditingEntityListener.class)
public class DeviceData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Device ID is required")
    @Column(nullable = false)
    private String deviceId;

    @NotBlank(message = "User ID is required")
    @Column(nullable = false)
    private String userId;

    @NotBlank(message = "Sensor type is required")
    @Column(nullable = false)
    private String sensorType;

    @NotNull(message = "Timestamp is required")
    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(columnDefinition = "TEXT")
    private String value;

    @Column(length = 50)
    private String unit;

    @Column(length = 100)
    private String location;

    @Column(length = 1000)
    private String metadata;

    @Column(length = 100)
    private String quality;

    @Column(length = 50)
    private String dataType;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    // Constructors
    public DeviceData() {}

    public DeviceData(String deviceId, String userId, String sensorType, LocalDateTime timestamp, String value) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.sensorType = sensorType;
        this.timestamp = timestamp;
        this.value = value;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSensorType() {
        return sensorType;
    }

    public void setSensorType(String sensorType) {
        this.sensorType = sensorType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getQuality() {
        return quality;
    }

    public void setQuality(String quality) {
        this.quality = quality;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // Utility methods
    public Double getNumericValue() {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean isNumeric() {
        return getNumericValue() != null;
    }

    public boolean isHighQuality() {
        return "HIGH".equalsIgnoreCase(quality);
    }

    // Equals and HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceData that = (DeviceData) o;
        return Objects.equals(id, that.id) && Objects.equals(deviceId, that.deviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, deviceId);
    }

    @Override
    public String toString() {
        return "DeviceData{" +
                "id=" + id +
                ", deviceId='" + deviceId + '\'' +
                ", userId='" + userId + '\'' +
                ", sensorType='" + sensorType + '\'' +
                ", timestamp=" + timestamp +
                ", value='" + value + '\'' +
                ", unit='" + unit + '\'' +
                '}';
    }
}
