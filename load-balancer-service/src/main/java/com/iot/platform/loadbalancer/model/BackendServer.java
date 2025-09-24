package com.iot.platform.loadbalancer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Backend Server Entity
 * 
 * Represents a backend server in the load balancer pool with
 * configuration, health status, and performance metrics.
 */
@Entity
@Table(name = "backend_servers")
public class BackendServer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "server_id", unique = true, nullable = false)
    private String serverId;
    
    @NotBlank
    @Column(name = "host", nullable = false)
    private String host;
    
    @NotNull
    @Min(1)
    @Max(65535)
    @Column(name = "port", nullable = false)
    private Integer port;
    
    @Column(name = "protocol")
    private String protocol = "http";
    
    @Column(name = "path")
    private String path = "/";
    
    @NotNull
    @Min(1)
    @Max(100)
    @Column(name = "weight", nullable = false)
    private Integer weight = 1;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ServerStatus status = ServerStatus.ACTIVE;
    
    @Column(name = "health_check_url")
    private String healthCheckUrl;
    
    @Column(name = "health_check_interval")
    private Integer healthCheckInterval = 30; // seconds
    
    @Column(name = "health_check_timeout")
    private Integer healthCheckTimeout = 5; // seconds
    
    @Column(name = "max_connections")
    private Integer maxConnections = 1000;
    
    @Column(name = "current_connections")
    private Integer currentConnections = 0;
    
    @Column(name = "response_time_avg")
    private Long responseTimeAvg = 0L; // milliseconds
    
    @Column(name = "response_time_max")
    private Long responseTimeMax = 0L; // milliseconds
    
    @Column(name = "requests_per_second")
    private Double requestsPerSecond = 0.0;
    
    @Column(name = "error_rate")
    private Double errorRate = 0.0;
    
    @Column(name = "last_health_check")
    private LocalDateTime lastHealthCheck;
    
    @Column(name = "last_response_time")
    private Long lastResponseTime = 0L;
    
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON metadata
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public BackendServer() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public BackendServer(String serverId, String host, Integer port) {
        this();
        this.serverId = serverId;
        this.host = host;
        this.port = port;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getServerId() {
        return serverId;
    }
    
    public void setServerId(String serverId) {
        this.serverId = serverId;
    }
    
    public String getHost() {
        return host;
    }
    
    public void setHost(String host) {
        this.host = host;
    }
    
    public Integer getPort() {
        return port;
    }
    
    public void setPort(Integer port) {
        this.port = port;
    }
    
    public String getProtocol() {
        return protocol;
    }
    
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public Integer getWeight() {
        return weight;
    }
    
    public void setWeight(Integer weight) {
        this.weight = weight;
    }
    
    public ServerStatus getStatus() {
        return status;
    }
    
    public void setStatus(ServerStatus status) {
        this.status = status;
    }
    
    public String getHealthCheckUrl() {
        return healthCheckUrl;
    }
    
    public void setHealthCheckUrl(String healthCheckUrl) {
        this.healthCheckUrl = healthCheckUrl;
    }
    
    public Integer getHealthCheckInterval() {
        return healthCheckInterval;
    }
    
    public void setHealthCheckInterval(Integer healthCheckInterval) {
        this.healthCheckInterval = healthCheckInterval;
    }
    
    public Integer getHealthCheckTimeout() {
        return healthCheckTimeout;
    }
    
    public void setHealthCheckTimeout(Integer healthCheckTimeout) {
        this.healthCheckTimeout = healthCheckTimeout;
    }
    
    public Integer getMaxConnections() {
        return maxConnections;
    }
    
    public void setMaxConnections(Integer maxConnections) {
        this.maxConnections = maxConnections;
    }
    
    public Integer getCurrentConnections() {
        return currentConnections;
    }
    
    public void setCurrentConnections(Integer currentConnections) {
        this.currentConnections = currentConnections;
    }
    
    public Long getResponseTimeAvg() {
        return responseTimeAvg;
    }
    
    public void setResponseTimeAvg(Long responseTimeAvg) {
        this.responseTimeAvg = responseTimeAvg;
    }
    
    public Long getResponseTimeMax() {
        return responseTimeMax;
    }
    
    public void setResponseTimeMax(Long responseTimeMax) {
        this.responseTimeMax = responseTimeMax;
    }
    
    public Double getRequestsPerSecond() {
        return requestsPerSecond;
    }
    
    public void setRequestsPerSecond(Double requestsPerSecond) {
        this.requestsPerSecond = requestsPerSecond;
    }
    
    public Double getErrorRate() {
        return errorRate;
    }
    
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
    
    public LocalDateTime getLastHealthCheck() {
        return lastHealthCheck;
    }
    
    public void setLastHealthCheck(LocalDateTime lastHealthCheck) {
        this.lastHealthCheck = lastHealthCheck;
    }
    
    public Long getLastResponseTime() {
        return lastResponseTime;
    }
    
    public void setLastResponseTime(Long lastResponseTime) {
        this.lastResponseTime = lastResponseTime;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Business methods
    public String getUrl() {
        return protocol + "://" + host + ":" + port + path;
    }
    
    public boolean isHealthy() {
        return status == ServerStatus.ACTIVE && 
               (lastHealthCheck == null || 
                lastHealthCheck.isAfter(LocalDateTime.now().minusSeconds(healthCheckInterval * 2)));
    }
    
    public boolean isAvailable() {
        return status == ServerStatus.ACTIVE && 
               currentConnections < maxConnections;
    }
    
    public void incrementConnections() {
        this.currentConnections++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void decrementConnections() {
        if (this.currentConnections > 0) {
            this.currentConnections--;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateResponseTime(Long responseTime) {
        this.lastResponseTime = responseTime;
        this.responseTimeMax = Math.max(this.responseTimeMax, responseTime);
        this.responseTimeAvg = (this.responseTimeAvg + responseTime) / 2;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markHealthy() {
        this.status = ServerStatus.ACTIVE;
        this.lastHealthCheck = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markUnhealthy() {
        this.status = ServerStatus.UNHEALTHY;
        this.lastHealthCheck = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markMaintenance() {
        this.status = ServerStatus.MAINTENANCE;
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "BackendServer{" +
                "id=" + id +
                ", serverId='" + serverId + '\'' +
                ", host='" + host + '\'' +
                ", port=" + port +
                ", status=" + status +
                ", weight=" + weight +
                ", currentConnections=" + currentConnections +
                ", maxConnections=" + maxConnections +
                '}';
    }
}
