package com.iot.platform.chaos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Chaos Experiment Entity
 * 
 * Represents a chaos engineering experiment with configuration,
 * execution status, and results tracking.
 */
@Entity
@Table(name = "chaos_experiments")
public class ChaosExperiment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "experiment_id", unique = true, nullable = false)
    private String experimentId;
    
    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "experiment_type", nullable = false)
    private ChaosExperimentType experimentType;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ChaosExperimentStatus status;
    
    @Column(name = "target_service")
    private String targetService;
    
    @Column(name = "target_pod")
    private String targetPod;
    
    @Column(name = "target_namespace")
    private String targetNamespace;
    
    @Column(name = "configuration", columnDefinition = "TEXT")
    private String configuration; // JSON configuration
    
    @Column(name = "duration_seconds")
    private Integer durationSeconds;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "results", columnDefinition = "TEXT")
    private String results; // JSON results
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "success_rate")
    private Double successRate;
    
    @Column(name = "failure_count")
    private Integer failureCount;
    
    @Column(name = "total_requests")
    private Integer totalRequests;
    
    // Constructors
    public ChaosExperiment() {
        this.createdAt = LocalDateTime.now();
        this.status = ChaosExperimentStatus.CREATED;
        this.failureCount = 0;
        this.totalRequests = 0;
        this.successRate = 0.0;
    }
    
    public ChaosExperiment(String experimentId, String name, ChaosExperimentType experimentType) {
        this();
        this.experimentId = experimentId;
        this.name = name;
        this.experimentType = experimentType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getExperimentId() {
        return experimentId;
    }
    
    public void setExperimentId(String experimentId) {
        this.experimentId = experimentId;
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
    
    public ChaosExperimentType getExperimentType() {
        return experimentType;
    }
    
    public void setExperimentType(ChaosExperimentType experimentType) {
        this.experimentType = experimentType;
    }
    
    public ChaosExperimentStatus getStatus() {
        return status;
    }
    
    public void setStatus(ChaosExperimentStatus status) {
        this.status = status;
    }
    
    public String getTargetService() {
        return targetService;
    }
    
    public void setTargetService(String targetService) {
        this.targetService = targetService;
    }
    
    public String getTargetPod() {
        return targetPod;
    }
    
    public void setTargetPod(String targetPod) {
        this.targetPod = targetPod;
    }
    
    public String getTargetNamespace() {
        return targetNamespace;
    }
    
    public void setTargetNamespace(String targetNamespace) {
        this.targetNamespace = targetNamespace;
    }
    
    public String getConfiguration() {
        return configuration;
    }
    
    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }
    
    public Integer getDurationSeconds() {
        return durationSeconds;
    }
    
    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getResults() {
        return results;
    }
    
    public void setResults(String results) {
        this.results = results;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(Double successRate) {
        this.successRate = successRate;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public Integer getTotalRequests() {
        return totalRequests;
    }
    
    public void setTotalRequests(Integer totalRequests) {
        this.totalRequests = totalRequests;
    }
    
    // Business methods
    public void start() {
        this.status = ChaosExperimentStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
    }
    
    public void complete() {
        this.status = ChaosExperimentStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }
    
    public void fail(String errorMessage) {
        this.status = ChaosExperimentStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }
    
    public void cancel() {
        this.status = ChaosExperimentStatus.CANCELLED;
        this.completedAt = LocalDateTime.now();
    }
    
    public boolean isRunning() {
        return this.status == ChaosExperimentStatus.RUNNING;
    }
    
    public boolean isCompleted() {
        return this.status == ChaosExperimentStatus.COMPLETED;
    }
    
    public boolean isFailed() {
        return this.status == ChaosExperimentStatus.FAILED;
    }
    
    public void updateMetrics(int totalRequests, int failureCount) {
        this.totalRequests = totalRequests;
        this.failureCount = failureCount;
        this.successRate = totalRequests > 0 ? (double) (totalRequests - failureCount) / totalRequests * 100 : 0.0;
    }
    
    @Override
    public String toString() {
        return "ChaosExperiment{" +
                "id=" + id +
                ", experimentId='" + experimentId + '\'' +
                ", name='" + name + '\'' +
                ", experimentType=" + experimentType +
                ", status=" + status +
                ", targetService='" + targetService + '\'' +
                ", successRate=" + successRate +
                '}';
    }
}
