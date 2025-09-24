# 🏗️ System Design Scenarios - IoT Microservices Platform

## 🎯 Scenario 1: Design a Global IoT Platform

### Requirements
Design a global IoT platform that can:
- Handle 100 million devices worldwide
- Process 1 billion data points per day
- Support real-time analytics with sub-second response
- Ensure 99.99% uptime
- Comply with GDPR, CCPA, and other privacy regulations
- Support multi-tenant architecture

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                    Global IoT Platform                          │
├─────────────────────────────────────────────────────────────────┤
│  Edge Computing Layer                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Edge       │ │   Edge       │ │   Edge       │ │   Edge       │ │
│  │ Gateway      │ │ Gateway      │ │ Gateway      │ │ Gateway      │ │
│  │ (US-East)    │ │ (EU-West)    │ │ (Asia-Pac)   │ │ (US-West)    │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Regional Data Centers                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Region 1   │ │   Region 2   │ │   Region 3   │ │   Region 4   │ │
│  │ (US-East)    │ │ (EU-West)    │ │ (Asia-Pac)   │ │ (US-West)    │ │
│  │             │ │             │ │             │ │             │ │
│  │ • Kafka      │ │ • Kafka      │ │ • Kafka      │ │ • Kafka      │ │
│  │ • Processing │ │ • Processing │ │ • Processing │ │ • Processing │ │
│  │ • Storage    │ │ • Storage    │ │ • Storage    │ │ • Storage    │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Global Services Layer                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Global    │ │   Global    │ │   Global    │ │   Global    │ │
│  │   API       │ │   Config    │ │   Auth      │ │   Monitor   │ │
│  │  Gateway    │ │   Server    │ │  Service    │ │   Service   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Data Lake & Analytics                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Data      │ │   Data      │ │   Real-time │ │   Batch    │ │
│  │   Lake      │ │  Warehouse  │ │  Analytics  │ │  Analytics │ │
│  │ (Raw Data)  │ │(Processed)  │ │  (Stream)   │ │  (Spark)   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Key Design Decisions

#### 1. Multi-Region Architecture
- **Edge Computing**: Process data closer to devices
- **Regional Data Centers**: Reduce latency, comply with data residency
- **Global Services**: Centralized management and coordination
- **Data Replication**: Cross-region replication for disaster recovery

#### 2. Data Pipeline Architecture
```java
// Global Data Pipeline
@Component
public class GlobalDataPipeline {
    
    @Autowired
    private RegionalDataProcessor regionalProcessor;
    
    @Autowired
    private GlobalDataAggregator globalAggregator;
    
    public void processGlobalData(DeviceData data) {
        // Route to appropriate region
        String region = determineRegion(data.getDeviceId());
        
        // Process regionally
        regionalProcessor.process(data, region);
        
        // Aggregate globally
        globalAggregator.aggregate(data, region);
    }
    
    private String determineRegion(String deviceId) {
        // Use consistent hashing to determine region
        return regionRouter.getRegion(deviceId);
    }
}
```

#### 3. Multi-Tenant Architecture
```java
// Multi-tenant Data Isolation
@Component
public class TenantAwareDataService {
    
    public DeviceData getDeviceData(String deviceId, String tenantId) {
        // Ensure tenant isolation
        validateTenantAccess(deviceId, tenantId);
        
        // Add tenant context to query
        return deviceRepository.findByDeviceIdAndTenantId(deviceId, tenantId);
    }
    
    private void validateTenantAccess(String deviceId, String tenantId) {
        if (!deviceBelongsToTenant(deviceId, tenantId)) {
            throw new AccessDeniedException("Device does not belong to tenant");
        }
    }
}
```

### Scalability Considerations
- **Horizontal Scaling**: Auto-scaling based on load
- **Data Partitioning**: Time-based and device-based partitioning
- **Caching Strategy**: Multi-level caching (L1, L2, L3)
- **Load Balancing**: Global load balancing with health checks

### Security & Compliance
- **Data Encryption**: End-to-end encryption
- **Privacy Compliance**: GDPR, CCPA compliance
- **Access Control**: Role-based access control
- **Audit Logging**: Comprehensive audit trails

---

## 🎯 Scenario 2: Real-Time Analytics System

### Requirements
Design a real-time analytics system that can:
- Process 10 million events per second
- Provide sub-second query responses
- Support complex analytical queries
- Handle data schema evolution
- Ensure data consistency

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                Real-Time Analytics System                       │
├─────────────────────────────────────────────────────────────────┤
│  Data Ingestion Layer                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Kafka     │ │   Kafka     │ │   Kafka     │ │   Kafka     │ │
│  │  Cluster 1  │ │  Cluster 2  │ │  Cluster 3  │ │  Cluster 4  │ │
│  │ (1000       │ │ (1000       │ │ (1000       │ │ (1000       │ │
│  │  partitions)│ │  partitions)│ │  partitions)│ │  partitions)│ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Stream Processing Layer                                        │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Apache    │ │   Apache    │ │   Apache    │ │   Apache    │ │
│  │    Flink    │ │    Flink    │ │    Flink    │ │    Flink    │ │
│  │  Cluster 1  │ │  Cluster 2  │ │  Cluster 3  │ │  Cluster 4  │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Storage Layer                                                  │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   ClickHouse│ │   ClickHouse│ │   ClickHouse│ │   ClickHouse│ │
│  │  Cluster 1  │ │  Cluster 2  │ │  Cluster 3  │ │  Cluster 4  │ │
│  │ (Columnar)  │ │ (Columnar)  │ │ (Columnar)  │ │ (Columnar)  │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Query Layer                                                    │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Query     │ │   Query     │ │   Query     │ │   Query     │ │
│  │  Engine 1   │ │  Engine 2   │ │  Engine 3   │ │  Engine 4   │ │
│  │ (Sub-second)│ │ (Sub-second)│ │ (Sub-second)│ │ (Sub-second)│ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Implementation Details

#### 1. Stream Processing Pipeline
```java
// Real-time Stream Processing
@Component
public class RealTimeAnalyticsProcessor {
    
    @Autowired
    private FlinkStreamProcessor flinkProcessor;
    
    public void processStream(DataStream<DeviceEvent> stream) {
        stream
            .keyBy(DeviceEvent::getDeviceId)
            .window(TumblingProcessingTimeWindows.of(Time.seconds(1)))
            .aggregate(
                new DeviceEventAggregator(),
                new DeviceEventWindowFunction()
            )
            .addSink(new ClickHouseSink());
    }
}

// Custom Aggregator
public class DeviceEventAggregator implements AggregateFunction<DeviceEvent, DeviceEventAccumulator, DeviceEventResult> {
    
    @Override
    public DeviceEventAccumulator createAccumulator() {
        return new DeviceEventAccumulator();
    }
    
    @Override
    public DeviceEventAccumulator add(DeviceEvent event, DeviceEventAccumulator accumulator) {
        accumulator.addEvent(event);
        return accumulator;
    }
    
    @Override
    public DeviceEventResult getResult(DeviceEventAccumulator accumulator) {
        return accumulator.getResult();
    }
    
    @Override
    public DeviceEventAccumulator merge(DeviceEventAccumulator a, DeviceEventAccumulator b) {
        return a.merge(b);
    }
}
```

#### 2. Query Optimization
```java
// Optimized Query Service
@Service
public class OptimizedQueryService {
    
    @Autowired
    private ClickHouseClient clickHouseClient;
    
    @Autowired
    private QueryCache queryCache;
    
    public QueryResult executeQuery(QueryRequest request) {
        // Check cache first
        String cacheKey = generateCacheKey(request);
        QueryResult cachedResult = queryCache.get(cacheKey);
        if (cachedResult != null) {
            return cachedResult;
        }
        
        // Execute optimized query
        QueryResult result = clickHouseClient.execute(optimizeQuery(request));
        
        // Cache result
        queryCache.put(cacheKey, result, Duration.ofMinutes(5));
        
        return result;
    }
    
    private String optimizeQuery(QueryRequest request) {
        // Apply query optimizations
        return QueryOptimizer.optimize(request.getQuery());
    }
}
```

### Performance Optimizations
- **Data Partitioning**: Time-based partitioning for efficient queries
- **Indexing Strategy**: Composite indexes for common query patterns
- **Compression**: Columnar compression for storage efficiency
- **Caching**: Multi-level caching for frequently accessed data

---

## 🎯 Scenario 3: Disaster Recovery System

### Requirements
Design a disaster recovery system that can:
- Ensure 99.99% uptime
- Recover from regional failures in under 5 minutes
- Maintain data consistency across regions
- Support zero data loss
- Provide automated failover

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                Disaster Recovery System                         │
├─────────────────────────────────────────────────────────────────┤
│  Primary Region (US-East)                                       │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Active    │ │   Active    │ │   Active    │ │   Active    │ │
│  │   Services  │ │   Database  │ │   Message   │ │   Storage   │ │
│  │             │ │   Cluster   │ │   Queue     │ │   Cluster   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
│           │               │               │               │      │
│           │               │               │               │      │
│           ▼               ▼               ▼               ▼      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Cross-    │ │   Database  │ │   Message    │ │   Storage   │ │
│  │   Region    │ │ Replication │ │ Replication  │ │ Replication │ │
│  │ Monitoring  │ │             │ │              │ │             │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Secondary Region (EU-West)                                     │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Standby   │ │   Standby   │ │   Standby   │ │   Standby   │ │
│  │   Services  │ │   Database  │ │   Message   │ │   Storage   │ │
│  │             │ │   Cluster   │ │   Queue     │ │   Cluster   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
│           │               │               │               │      │
│           │               │               │               │      │
│           ▼               ▼               ▼               ▼      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Failover  │ │   Database  │ │   Message    │ │   Storage   │ │
│  │   Manager   │ │   Sync      │ │   Sync       │ │   Sync      │ │
│  │             │ │             │ │              │ │             │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Implementation Details

#### 1. Automated Failover System
```java
// Disaster Recovery Manager
@Component
public class DisasterRecoveryManager {
    
    @Autowired
    private HealthCheckService healthCheckService;
    
    @Autowired
    private FailoverService failoverService;
    
    @Scheduled(fixedDelay = 30000) // Check every 30 seconds
    public void monitorSystemHealth() {
        HealthStatus primaryHealth = healthCheckService.checkPrimaryRegion();
        
        if (primaryHealth.isUnhealthy()) {
            logger.warn("Primary region unhealthy, initiating failover");
            initiateFailover();
        }
    }
    
    private void initiateFailover() {
        try {
            // 1. Validate secondary region health
            HealthStatus secondaryHealth = healthCheckService.checkSecondaryRegion();
            if (!secondaryHealth.isHealthy()) {
                throw new FailoverException("Secondary region is not healthy");
            }
            
            // 2. Stop traffic to primary region
            trafficManager.stopTrafficToPrimary();
            
            // 3. Promote secondary region to primary
            failoverService.promoteSecondaryToPrimary();
            
            // 4. Update DNS and load balancer configuration
            dnsManager.updateRouting();
            
            // 5. Notify monitoring systems
            alertingService.sendFailoverNotification();
            
            logger.info("Failover completed successfully");
            
        } catch (Exception e) {
            logger.error("Failover failed", e);
            alertingService.sendFailoverFailureAlert(e);
        }
    }
}
```

#### 2. Data Replication Strategy
```java
// Cross-Region Data Replication
@Component
public class CrossRegionReplicator {
    
    @Autowired
    private PrimaryDatabase primaryDb;
    
    @Autowired
    private SecondaryDatabase secondaryDb;
    
    @EventListener
    public void handleDataChange(DataChangeEvent event) {
        try {
            // Replicate to secondary region
            secondaryDb.replicate(event.getData());
            
            // Log replication success
            replicationLogger.logSuccess(event);
            
        } catch (Exception e) {
            // Handle replication failure
            handleReplicationFailure(event, e);
        }
    }
    
    private void handleReplicationFailure(DataChangeEvent event, Exception e) {
        // Queue for retry
        retryQueue.add(event);
        
        // Alert if critical
        if (event.isCritical()) {
            alertingService.sendReplicationFailureAlert(event, e);
        }
    }
}
```

### Recovery Procedures
1. **Detection**: Automated health monitoring
2. **Validation**: Verify secondary region readiness
3. **Failover**: Automated traffic routing
4. **Recovery**: Data synchronization and validation
5. **Testing**: Automated recovery testing

---

## 🎯 Scenario 4: Multi-Tenant SaaS Platform

### Requirements
Design a multi-tenant SaaS platform that can:
- Support 10,000+ tenants
- Ensure complete data isolation
- Provide tenant-specific customization
- Support different pricing tiers
- Ensure compliance with data residency requirements

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                Multi-Tenant SaaS Platform                      │
├─────────────────────────────────────────────────────────────────┤
│  Tenant Management Layer                                        │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Tenant    │ │   Tenant    │ │   Tenant    │ │   Tenant    │ │
│  │  Registry   │ │   Config    │ │   Billing   │ │   Analytics │ │
│  │             │ │   Service   │ │   Service   │ │   Service   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Data Isolation Layer                                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Database  │ │   Database  │ │   Database  │ │   Database  │ │
│  │  Per Tenant │ │  Per Tenant │ │  Per Tenant │ │  Per Tenant │ │
│  │             │ │             │ │             │ │             │ │
│  │ • Tenant A  │ │ • Tenant B  │ │ • Tenant C  │ │ • Tenant D  │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Application Layer                                              │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Tenant    │ │   Tenant    │ │   Tenant    │ │   Tenant    │ │
│  │  Aware      │ │  Aware      │ │  Aware      │ │  Aware      │ │
│  │  Services   │ │  Services   │ │  Services   │ │  Services   │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Implementation Details

#### 1. Tenant-Aware Data Access
```java
// Tenant-Aware Repository
@Repository
public class TenantAwareDeviceRepository {
    
    @Autowired
    private TenantContext tenantContext;
    
    @Autowired
    private DatabaseRouter databaseRouter;
    
    public Device findById(String deviceId) {
        String tenantId = tenantContext.getCurrentTenantId();
        DataSource dataSource = databaseRouter.getDataSource(tenantId);
        
        return dataSource.getDeviceRepository().findById(deviceId);
    }
    
    public List<Device> findByTenantId(String tenantId) {
        DataSource dataSource = databaseRouter.getDataSource(tenantId);
        return dataSource.getDeviceRepository().findAll();
    }
}

// Tenant Context
@Component
public class TenantContext {
    
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    
    public void setCurrentTenant(String tenantId) {
        currentTenant.set(tenantId);
    }
    
    public String getCurrentTenantId() {
        String tenantId = currentTenant.get();
        if (tenantId == null) {
            throw new TenantNotSetException("Tenant context not set");
        }
        return tenantId;
    }
    
    public void clear() {
        currentTenant.remove();
    }
}
```

#### 2. Tenant Configuration Management
```java
// Tenant Configuration Service
@Service
public class TenantConfigurationService {
    
    @Autowired
    private ConfigurationRepository configRepository;
    
    public TenantConfiguration getConfiguration(String tenantId) {
        return configRepository.findByTenantId(tenantId);
    }
    
    public void updateConfiguration(String tenantId, TenantConfiguration config) {
        validateConfiguration(config);
        configRepository.save(config);
        
        // Notify services of configuration change
        eventPublisher.publishEvent(new TenantConfigurationChangedEvent(tenantId, config));
    }
    
    private void validateConfiguration(TenantConfiguration config) {
        // Validate configuration against tenant's pricing tier
        PricingTier tier = config.getPricingTier();
        if (config.getMaxDevices() > tier.getMaxDevices()) {
            throw new ConfigurationValidationException("Exceeds tier limits");
        }
    }
}
```

### Data Isolation Strategies
1. **Database per Tenant**: Complete isolation
2. **Schema per Tenant**: Shared database, separate schemas
3. **Row-Level Security**: Shared tables with tenant filtering
4. **Hybrid Approach**: Combination based on tenant size

### Customization Features
- **Feature Flags**: Tenant-specific feature enablement
- **UI Customization**: Branding and theme customization
- **Workflow Customization**: Business process customization
- **Integration Customization**: API and webhook customization

---

## 🎯 Scenario 5: Edge Computing Architecture

### Requirements
Design an edge computing architecture that can:
- Process data at the edge for low latency
- Synchronize with cloud services
- Handle offline scenarios
- Ensure data consistency
- Support real-time decision making

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                Edge Computing Architecture                      │
├─────────────────────────────────────────────────────────────────┤
│  Edge Devices Layer                                             │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   IoT       │ │   IoT       │ │   IoT       │ │   IoT       │ │
│  │  Device 1   │ │  Device 2   │ │  Device 3   │ │  Device 4   │ │
│  │             │ │             │ │             │ │             │ │
│  │ • Sensors   │ │ • Sensors   │ │ • Sensors   │ │ • Sensors   │ │
│  │ • Actuators │ │ • Actuators │ │ • Actuators │ │ • Actuators │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
│           │               │               │               │      │
│           ▼               ▼               ▼               ▼      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Edge      │ │   Edge      │ │   Edge      │ │   Edge      │ │
│  │  Gateway 1  │ │  Gateway 2  │ │  Gateway 3  │ │  Gateway 4  │ │
│  │             │ │             │ │             │ │             │ │
│  │ • Processing│ │ • Processing│ │ • Processing│ │ • Processing│ │
│  │ • Storage   │ │ • Storage   │ │ • Storage   │ │ • Storage   │ │
│  │ • Sync      │ │ • Sync      │ │ • Sync      │ │ • Sync      │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Cloud Services Layer                                           │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Cloud     │ │   Cloud     │ │   Cloud     │ │   Cloud     │ │
│  │  Gateway    │ │  Analytics  │ │  Storage    │ │  Management │ │
│  │             │ │  Service    │ │  Service    │ │  Service    │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Implementation Details

#### 1. Edge Processing Service
```java
// Edge Processing Service
@Component
public class EdgeProcessingService {
    
    @Autowired
    private LocalStorageService localStorage;
    
    @Autowired
    private CloudSyncService cloudSync;
    
    @Autowired
    private OfflineManager offlineManager;
    
    public void processDeviceData(DeviceData data) {
        try {
            // Process data locally
            ProcessedData processedData = localProcessor.process(data);
            
            // Store locally
            localStorage.store(processedData);
            
            // Sync with cloud if online
            if (isOnline()) {
                cloudSync.sync(processedData);
            } else {
                offlineManager.queueForSync(processedData);
            }
            
        } catch (Exception e) {
            logger.error("Edge processing failed", e);
            handleProcessingFailure(data, e);
        }
    }
    
    private boolean isOnline() {
        return networkManager.isConnected();
    }
}
```

#### 2. Offline Management
```java
// Offline Management Service
@Component
public class OfflineManager {
    
    @Autowired
    private LocalQueue localQueue;
    
    @Autowired
    private CloudSyncService cloudSync;
    
    public void queueForSync(ProcessedData data) {
        localQueue.enqueue(data);
        
        // Start background sync process
        scheduleSync();
    }
    
    @Scheduled(fixedDelay = 60000) // Every minute
    public void syncWithCloud() {
        if (isOnline() && !localQueue.isEmpty()) {
            List<ProcessedData> dataToSync = localQueue.dequeueAll();
            
            for (ProcessedData data : dataToSync) {
                try {
                    cloudSync.sync(data);
                } catch (Exception e) {
                    // Re-queue if sync fails
                    localQueue.enqueue(data);
                    logger.error("Sync failed, re-queuing data", e);
                }
            }
        }
    }
}
```

### Edge Computing Benefits
- **Low Latency**: Process data closer to source
- **Bandwidth Optimization**: Reduce data transmission
- **Offline Capability**: Continue operation without connectivity
- **Real-time Decisions**: Immediate response to events
- **Cost Optimization**: Reduce cloud processing costs

---

## 🎯 Scenario 6: Machine Learning Pipeline

### Requirements
Design a machine learning pipeline that can:
- Process real-time IoT data for ML training
- Support multiple ML models
- Provide real-time predictions
- Handle model versioning and deployment
- Ensure model performance monitoring

### Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                Machine Learning Pipeline                       │
├─────────────────────────────────────────────────────────────────┤
│  Data Ingestion & Preprocessing                                │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Real-time │ │   Batch      │ │   Feature    │ │   Data      │ │
│  │   Ingestion │ │   Ingestion  │ │  Engineering │ │ Validation  │ │
│  │   (Kafka)   │ │   (Spark)    │ │   (Flink)    │ │   (Python)  │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Model Training & Management                                    │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Model     │ │   Model     │ │   Model     │ │   Model     │ │
│  │  Training   │ │  Validation │ │  Registry   │ │  Versioning │ │
│  │ (MLflow)    │ │ (MLflow)    │ │ (MLflow)    │ │ (MLflow)    │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│  Model Serving & Inference                                      │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ │
│  │   Model     │ │   Real-time  │ │   Batch      │ │   Model     │ │
│  │  Serving    │ │  Inference   │ │  Inference   │ │ Monitoring  │ │
│  │ (TensorFlow)│ │ (Kafka)      │ │ (Spark)      │ │ (Prometheus)│ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

### Implementation Details

#### 1. Real-time Feature Engineering
```python
# Real-time Feature Engineering with Flink
class RealTimeFeatureEngineering:
    
    def __init__(self):
        self.feature_store = FeatureStore()
        self.model_registry = ModelRegistry()
    
    def process_stream(self, data_stream):
        # Extract features
        features = data_stream.map(self.extract_features)
        
        # Apply feature transformations
        transformed_features = features.map(self.transform_features)
        
        # Store features
        transformed_features.add_sink(self.feature_store)
        
        # Generate predictions
        predictions = transformed_features.map(self.generate_predictions)
        
        return predictions
    
    def extract_features(self, data):
        # Extract time-based features
        features = {
            'hour': data.timestamp.hour,
            'day_of_week': data.timestamp.weekday(),
            'is_weekend': data.timestamp.weekday() >= 5
        }
        
        # Extract device-specific features
        features.update({
            'device_age': self.calculate_device_age(data.device_id),
            'usage_pattern': self.get_usage_pattern(data.device_id)
        })
        
        return features
    
    def generate_predictions(self, features):
        # Load latest model
        model = self.model_registry.get_latest_model()
        
        # Generate prediction
        prediction = model.predict(features)
        
        return {
            'device_id': features['device_id'],
            'prediction': prediction,
            'confidence': model.get_confidence(features),
            'timestamp': datetime.now()
        }
```

#### 2. Model Serving Service
```java
// Model Serving Service
@Service
public class ModelServingService {
    
    @Autowired
    private ModelRegistry modelRegistry;
    
    @Autowired
    private FeatureStore featureStore;
    
    public PredictionResult predict(String deviceId, Map<String, Object> features) {
        try {
            // Get latest model
            MLModel model = modelRegistry.getLatestModel();
            
            // Validate features
            validateFeatures(features);
            
            // Generate prediction
            double prediction = model.predict(features);
            
            // Calculate confidence
            double confidence = model.getConfidence(features);
            
            // Store prediction
            storePrediction(deviceId, prediction, confidence);
            
            return new PredictionResult(prediction, confidence, model.getVersion());
            
        } catch (Exception e) {
            logger.error("Prediction failed for device: {}", deviceId, e);
            throw new PredictionException("Failed to generate prediction", e);
        }
    }
    
    private void validateFeatures(Map<String, Object> features) {
        // Validate feature schema
        FeatureSchema schema = modelRegistry.getFeatureSchema();
        schema.validate(features);
    }
}
```

### ML Pipeline Benefits
- **Real-time Predictions**: Immediate insights from IoT data
- **Model Versioning**: Track and manage model versions
- **A/B Testing**: Compare model performance
- **Automated Retraining**: Continuous model improvement
- **Performance Monitoring**: Track model accuracy and drift

---

## 🎯 Conclusion

These system design scenarios demonstrate:

1. **Global Scale**: Handling millions of devices worldwide
2. **Real-time Processing**: Sub-second analytics and predictions
3. **Disaster Recovery**: Automated failover and data protection
4. **Multi-tenancy**: Complete data isolation and customization
5. **Edge Computing**: Low-latency processing at the edge
6. **Machine Learning**: End-to-end ML pipeline for IoT data

Each scenario includes:
- **Architecture diagrams** showing system components
- **Implementation details** with code examples
- **Key design decisions** and trade-offs
- **Scalability considerations** for growth
- **Security and compliance** requirements

Use these scenarios to practice system design interviews and demonstrate your architectural thinking skills. The key is to show not just what you would build, but why you would make specific architectural decisions and how you would handle the challenges that come with scale.
