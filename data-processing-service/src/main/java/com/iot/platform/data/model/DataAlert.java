package com.iot.platform.data.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Alert Entity
 * 
 * Represents alerts generated based on device data analysis.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Entity
@Table(name = "data_alerts", indexes = {
    @Index(name = "idx_data_alert_device_id", columnList = "deviceId"),
    @Index(name = "idx_data_alert_timestamp", columnList = "timestamp"),
    @Index(name = "idx_data_alert_severity", columnList = "severity"),
    @Index(name = "idx_data_alert_status", columnList = "status"),
    @Index(name = "idx_data_alert_user_id", columnList = "userId")
})
@EntityListeners(AuditingEntityListener.class)
public class DataAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Device ID is required")
    @Column(nullable = false)
    private String deviceId;

    @NotBlank(message = "User ID is required")
    @Column(nullable = false)
    private String userId;

    @NotBlank(message = "Alert type is required")
    @Column(nullable = false)
    private String alertType;

    @NotNull(message = "Severity is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertSeverity severity;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status = AlertStatus.ACTIVE;

    @NotBlank(message = "Message is required")
    @Column(nullable = false, length = 1000)
    private String message;

    @Column(length = 1000)
    private String description;

    @Column(length = 100)
    private String sensorType;

    @Column(length = 100)
    private String threshold;

    @Column(length = 100)
    private String actualValue;

    @Column(length = 100)
    private String location;

    @NotNull(message = "Timestamp is required")
    @Column(nullable = false)
    private LocalDateTime timestamp;

    private LocalDateTime acknowledgedAt;

    private LocalDateTime resolvedAt;

    @Column(length = 100)
    private String acknowledgedBy;

    @Column(length = 100)
    private String resolvedBy;

    @Column(length = 1000)
    private String resolutionNotes;

    @Column(length = 1000)
    private String metadata;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    // Constructors
    public DataAlert() {}

    public DataAlert(String deviceId, String userId, String alertType, AlertSeverity severity, 
                    String message, LocalDateTime timestamp) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.timestamp = timestamp;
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

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(AlertSeverity severity) {
        this.severity = severity;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSensorType() {
        return sensorType;
    }

    public void setSensorType(String sensorType) {
        this.sensorType = sensorType;
    }

    public String getThreshold() {
        return threshold;
    }

    public void setThreshold(String threshold) {
        this.threshold = threshold;
    }

    public String getActualValue() {
        return actualValue;
    }

    public void setActualValue(String actualValue) {
        this.actualValue = actualValue;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public LocalDateTime getAcknowledgedAt() {
        return acknowledgedAt;
    }

    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) {
        this.acknowledgedAt = acknowledgedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public void setAcknowledgedBy(String acknowledgedBy) {
        this.acknowledgedBy = acknowledgedBy;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // Utility methods
    public boolean isActive() {
        return status == AlertStatus.ACTIVE;
    }

    public boolean isAcknowledged() {
        return acknowledgedAt != null;
    }

    public boolean isResolved() {
        return status == AlertStatus.RESOLVED;
    }

    public boolean isCritical() {
        return severity == AlertSeverity.CRITICAL;
    }

    public boolean isHigh() {
        return severity == AlertSeverity.HIGH;
    }

    public void acknowledge(String acknowledgedBy) {
        this.status = AlertStatus.ACKNOWLEDGED;
        this.acknowledgedAt = LocalDateTime.now();
        this.acknowledgedBy = acknowledgedBy;
    }

    public void resolve(String resolvedBy, String resolutionNotes) {
        this.status = AlertStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
        this.resolvedBy = resolvedBy;
        this.resolutionNotes = resolutionNotes;
    }

    // Equals and HashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataAlert dataAlert = (DataAlert) o;
        return Objects.equals(id, dataAlert.id) && Objects.equals(deviceId, dataAlert.deviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, deviceId);
    }

    @Override
    public String toString() {
        return "DataAlert{" +
                "id=" + id +
                ", deviceId='" + deviceId + '\'' +
                ", userId='" + userId + '\'' +
                ", alertType='" + alertType + '\'' +
                ", severity=" + severity +
                ", status=" + status +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
