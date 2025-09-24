package com.iot.platform.router.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Routing Rule Entity
 * 
 * Represents a routing rule for intelligent API routing
 * with conditions, actions, and performance metrics.
 */
@Entity
@Table(name = "routing_rules")
public class RoutingRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "rule_name", unique = true, nullable = false)
    private String ruleName;
    
    @NotBlank
    @Column(name = "description")
    private String description;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RoutingRuleType ruleType;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private RulePriority priority = RulePriority.MEDIUM;
    
    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // JSON conditions
    
    @Column(name = "actions", columnDefinition = "TEXT")
    private String actions; // JSON actions
    
    @Column(name = "target_service")
    private String targetService;
    
    @Column(name = "target_url")
    private String targetUrl;
    
    @Column(name = "weight")
    private Integer weight = 100;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RuleStatus status = RuleStatus.ACTIVE;
    
    @Column(name = "match_count")
    private Long matchCount = 0L;
    
    @Column(name = "success_count")
    private Long successCount = 0L;
    
    @Column(name = "failure_count")
    private Long failureCount = 0L;
    
    @Column(name = "avg_response_time")
    private Long avgResponseTime = 0L;
    
    @Column(name = "last_match")
    private LocalDateTime lastMatch;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public RoutingRule() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public RoutingRule(String ruleName, String description, RoutingRuleType ruleType) {
        this();
        this.ruleName = ruleName;
        this.description = description;
        this.ruleType = ruleType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public RoutingRuleType getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(RoutingRuleType ruleType) {
        this.ruleType = ruleType;
    }
    
    public RulePriority getPriority() {
        return priority;
    }
    
    public void setPriority(RulePriority priority) {
        this.priority = priority;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public void setConditions(String conditions) {
        this.conditions = conditions;
    }
    
    public String getActions() {
        return actions;
    }
    
    public void setActions(String actions) {
        this.actions = actions;
    }
    
    public String getTargetService() {
        return targetService;
    }
    
    public void setTargetService(String targetService) {
        this.targetService = targetService;
    }
    
    public String getTargetUrl() {
        return targetUrl;
    }
    
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }
    
    public Integer getWeight() {
        return weight;
    }
    
    public void setWeight(Integer weight) {
        this.weight = weight;
    }
    
    public RuleStatus getStatus() {
        return status;
    }
    
    public void setStatus(RuleStatus status) {
        this.status = status;
    }
    
    public Long getMatchCount() {
        return matchCount;
    }
    
    public void setMatchCount(Long matchCount) {
        this.matchCount = matchCount;
    }
    
    public Long getSuccessCount() {
        return successCount;
    }
    
    public void setSuccessCount(Long successCount) {
        this.successCount = successCount;
    }
    
    public Long getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Long failureCount) {
        this.failureCount = failureCount;
    }
    
    public Long getAvgResponseTime() {
        return avgResponseTime;
    }
    
    public void setAvgResponseTime(Long avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }
    
    public LocalDateTime getLastMatch() {
        return lastMatch;
    }
    
    public void setLastMatch(LocalDateTime lastMatch) {
        this.lastMatch = lastMatch;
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
    public boolean isActive() {
        return status == RuleStatus.ACTIVE;
    }
    
    public double getSuccessRate() {
        if (matchCount == 0) {
            return 0.0;
        }
        return (double) successCount / matchCount * 100.0;
    }
    
    public double getFailureRate() {
        if (matchCount == 0) {
            return 0.0;
        }
        return (double) failureCount / matchCount * 100.0;
    }
    
    public void incrementMatchCount() {
        this.matchCount++;
        this.lastMatch = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void incrementSuccessCount() {
        this.successCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void incrementFailureCount() {
        this.failureCount++;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateResponseTime(Long responseTime) {
        if (this.avgResponseTime == 0) {
            this.avgResponseTime = responseTime;
        } else {
            this.avgResponseTime = (this.avgResponseTime + responseTime) / 2;
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    public void activate() {
        this.status = RuleStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void deactivate() {
        this.status = RuleStatus.INACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markForDeletion() {
        this.status = RuleStatus.DELETED;
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "RoutingRule{" +
                "id=" + id +
                ", ruleName='" + ruleName + '\'' +
                ", ruleType=" + ruleType +
                ", priority=" + priority +
                ", status=" + status +
                ", matchCount=" + matchCount +
                ", successRate=" + getSuccessRate() +
                '}';
    }
}
