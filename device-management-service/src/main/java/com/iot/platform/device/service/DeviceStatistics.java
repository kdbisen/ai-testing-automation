package com.iot.platform.device.service;

import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.model.DeviceType;

import java.util.Map;

/**
 * Device Statistics Data Transfer Object
 * 
 * Contains statistical information about devices in the platform.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
public class DeviceStatistics {

    private long totalDevices;
    private Map<DeviceStatus, Long> devicesByStatus;
    private Map<DeviceType, Long> devicesByType;
    private long onlineDevices;
    private long offlineDevices;
    private long devicesInError;
    private long devicesInMaintenance;
    private double onlinePercentage;
    private long devicesCreatedToday;
    private long devicesCreatedThisWeek;
    private long devicesCreatedThisMonth;

    // Constructors
    public DeviceStatistics() {}

    public DeviceStatistics(long totalDevices, Map<DeviceStatus, Long> devicesByStatus, 
                           Map<DeviceType, Long> devicesByType) {
        this.totalDevices = totalDevices;
        this.devicesByStatus = devicesByStatus;
        this.devicesByType = devicesByType;
        this.onlineDevices = devicesByStatus.getOrDefault(DeviceStatus.ONLINE, 0L);
        this.offlineDevices = devicesByStatus.getOrDefault(DeviceStatus.OFFLINE, 0L);
        this.devicesInError = devicesByStatus.getOrDefault(DeviceStatus.ERROR, 0L);
        this.devicesInMaintenance = devicesByStatus.getOrDefault(DeviceStatus.MAINTENANCE, 0L);
        this.onlinePercentage = totalDevices > 0 ? (double) onlineDevices / totalDevices * 100 : 0;
    }

    // Getters and Setters
    public long getTotalDevices() {
        return totalDevices;
    }

    public void setTotalDevices(long totalDevices) {
        this.totalDevices = totalDevices;
    }

    public Map<DeviceStatus, Long> getDevicesByStatus() {
        return devicesByStatus;
    }

    public void setDevicesByStatus(Map<DeviceStatus, Long> devicesByStatus) {
        this.devicesByStatus = devicesByStatus;
    }

    public Map<DeviceType, Long> getDevicesByType() {
        return devicesByType;
    }

    public void setDevicesByType(Map<DeviceType, Long> devicesByType) {
        this.devicesByType = devicesByType;
    }

    public long getOnlineDevices() {
        return onlineDevices;
    }

    public void setOnlineDevices(long onlineDevices) {
        this.onlineDevices = onlineDevices;
    }

    public long getOfflineDevices() {
        return offlineDevices;
    }

    public void setOfflineDevices(long offlineDevices) {
        this.offlineDevices = offlineDevices;
    }

    public long getDevicesInError() {
        return devicesInError;
    }

    public void setDevicesInError(long devicesInError) {
        this.devicesInError = devicesInError;
    }

    public long getDevicesInMaintenance() {
        return devicesInMaintenance;
    }

    public void setDevicesInMaintenance(long devicesInMaintenance) {
        this.devicesInMaintenance = devicesInMaintenance;
    }

    public double getOnlinePercentage() {
        return onlinePercentage;
    }

    public void setOnlinePercentage(double onlinePercentage) {
        this.onlinePercentage = onlinePercentage;
    }

    public long getDevicesCreatedToday() {
        return devicesCreatedToday;
    }

    public void setDevicesCreatedToday(long devicesCreatedToday) {
        this.devicesCreatedToday = devicesCreatedToday;
    }

    public long getDevicesCreatedThisWeek() {
        return devicesCreatedThisWeek;
    }

    public void setDevicesCreatedThisWeek(long devicesCreatedThisWeek) {
        this.devicesCreatedThisWeek = devicesCreatedThisWeek;
    }

    public long getDevicesCreatedThisMonth() {
        return devicesCreatedThisMonth;
    }

    public void setDevicesCreatedThisMonth(long devicesCreatedThisMonth) {
        this.devicesCreatedThisMonth = devicesCreatedThisMonth;
    }

    @Override
    public String toString() {
        return "DeviceStatistics{" +
                "totalDevices=" + totalDevices +
                ", onlineDevices=" + onlineDevices +
                ", offlineDevices=" + offlineDevices +
                ", devicesInError=" + devicesInError +
                ", devicesInMaintenance=" + devicesInMaintenance +
                ", onlinePercentage=" + onlinePercentage +
                '}';
    }
}
