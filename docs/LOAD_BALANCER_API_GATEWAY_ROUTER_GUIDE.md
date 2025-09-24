# 🚀 Load Balancer, API Gateway & Router Services - Comprehensive Guide

## 🎯 Overview

This document provides a comprehensive guide to the Load Balancer, API Gateway, and API Router services created for the IoT microservices platform, covering architecture, configuration, deployment, and operational aspects.

## 🏗️ Architecture Overview

### Service Hierarchy
```
Internet Traffic
       ↓
   API Router Service (Port 8087)
       ↓
   API Gateway Advanced (Port 8086)
       ↓
   Load Balancer Service (Port 8085)
       ↓
   Backend Services (Device Management, Data Processing, AI Integration)
```

### Service Responsibilities

#### 1. **API Router Service** (Port 8087)
- **Intelligent Routing**: ML-based traffic routing decisions
- **Traffic Analysis**: Real-time traffic pattern analysis
- **Performance Optimization**: Route optimization based on metrics
- **A/B Testing**: Traffic splitting for testing
- **Geographic Routing**: Location-based routing
- **Predictive Routing**: ML-based route prediction

#### 2. **API Gateway Advanced** (Port 8086)
- **Request Routing**: Dynamic service discovery and routing
- **Authentication & Authorization**: JWT, OAuth2, RBAC
- **Rate Limiting**: Redis-based rate limiting
- **Circuit Breaker**: Resilience4j circuit breaker patterns
- **Request/Response Transformation**: Header manipulation, body transformation
- **CORS Handling**: Cross-origin resource sharing
- **WebSocket Support**: Real-time communication
- **Monitoring**: Comprehensive metrics and tracing

#### 3. **Load Balancer Service** (Port 8085)
- **Multiple Algorithms**: Round Robin, Weighted Round Robin, Least Connections, IP Hash
- **Health Checks**: Automated server health monitoring
- **Session Affinity**: Sticky sessions for stateful applications
- **Performance Monitoring**: Response time, throughput, error rate tracking
- **Dynamic Server Management**: Add/remove servers dynamically
- **SSL Termination**: HTTPS termination and forwarding

## 🔧 Service Configurations

### Load Balancer Service Configuration

#### **Supported Algorithms**
```yaml
algorithms:
  ROUND_ROBIN: "Distributes requests evenly across all servers"
  WEIGHTED_ROUND_ROBIN: "Distributes requests based on server weights"
  LEAST_CONNECTIONS: "Routes to server with fewest active connections"
  WEIGHTED_LEAST_CONNECTIONS: "Routes based on connections and weights"
  IP_HASH: "Routes based on client IP hash for session affinity"
  URL_HASH: "Routes based on URL hash for consistent routing"
  RANDOM: "Randomly selects a server"
  LEAST_RESPONSE_TIME: "Routes to server with lowest response time"
  GEOGRAPHIC: "Routes based on geographic proximity"
  CUSTOM: "Custom algorithm implementation"
```

#### **Server Pool Configuration**
```yaml
server-pools:
  device-management:
    - server-id: device-1
      host: device-management-service-1
      port: 8080
      weight: 100
      max-connections: 1000
      health-check-url: /actuator/health
      health-check-interval: 30s
      health-check-timeout: 5s
  
  data-processing:
    - server-id: data-1
      host: data-processing-service-1
      port: 8080
      weight: 100
      max-connections: 2000
  
  ai-integration:
    - server-id: ai-1
      host: ai-integration-service-1
      port: 8080
      weight: 100
      max-connections: 500
```

### API Gateway Advanced Configuration

#### **Route Configuration**
```yaml
routes:
  device-management:
    uri: lb://device-management-service
    predicates:
      - Path=/api/devices/**
    filters:
      - StripPrefix=1
      - CircuitBreaker:
          name: device-management-cb
          fallbackUri: forward:/fallback/device-management
      - RequestRateLimiter:
          redis-rate-limiter.replenishRate: 100
          redis-rate-limiter.burstCapacity: 200
          key-resolver: "#{@userKeyResolver}"
      - AddRequestHeader:
          name: X-Gateway
          value: api-gateway
      - AddResponseHeader:
          name: X-Response-Time
          value: "${T(java.lang.System).currentTimeMillis()}"
```

#### **Circuit Breaker Configuration**
```yaml
resilience4j:
  circuitbreaker:
    instances:
      device-management-cb:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
        eventConsumerBufferSize: 10
        recordExceptions:
          - java.io.IOException
          - java.util.concurrent.TimeoutException
          - org.springframework.web.client.HttpServerErrorException
```

#### **Rate Limiting Configuration**
```yaml
gateway:
  rate-limit:
    enabled: true
    default-rate-limit:
      replenish-rate: 100
      burst-capacity: 200
    user-rate-limit:
      replenish-rate: 50
      burst-capacity: 100
    admin-rate-limit:
      replenish-rate: 200
      burst-capacity: 400
```

### API Router Service Configuration

#### **Intelligent Routing Rules**
```yaml
routing-rules:
  - name: "device-management-path"
    type: PATH_BASED
    priority: HIGH
    conditions:
      path: "/api/devices/**"
    actions:
      target-service: "device-management-service"
      algorithm: "WEIGHTED_ROUND_ROBIN"
    status: ACTIVE
  
  - name: "geographic-routing"
    type: GEOGRAPHIC
    priority: MEDIUM
    conditions:
      region: "us-east"
    actions:
      target-service: "device-management-service-us-east"
      algorithm: "ROUND_ROBIN"
    status: ACTIVE
  
  - name: "performance-based-routing"
    type: PERFORMANCE_BASED
    priority: MEDIUM
    conditions:
      response-time-threshold: 1000
    actions:
      target-service: "device-management-service-fast"
      algorithm: "LEAST_RESPONSE_TIME"
    status: ACTIVE
```

#### **Traffic Analysis Configuration**
```yaml
traffic-analysis:
  enabled: true
  analysis-interval: 60s
  metrics-retention: 24h
  anomaly-detection: true
  performance-thresholds:
    response-time: 1000ms
    error-rate: 5%
    throughput: 1000rps
```

#### **Machine Learning Configuration**
```yaml
machine-learning:
  enabled: true
  model-update-interval: 1h
  prediction-window: 5m
  features:
    - response-time
    - error-rate
    - throughput
    - server-load
    - geographic-location
    - time-of-day
    - day-of-week
```

## 🚀 Deployment Guide

### Docker Compose Deployment

#### **Load Balancer Service**
```yaml
load-balancer-service:
  build:
    context: ./load-balancer-service
    dockerfile: Dockerfile
  container_name: iot-load-balancer
  ports:
    - "8085:8085"
  environment:
    SPRING_PROFILES_ACTIVE: docker
    EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://service-registry:8761/eureka/
    SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/iot_platform
    SPRING_REDIS_HOST: redis
  depends_on:
    - postgres
    - redis
    - service-registry
  networks:
    - iot-platform-network
```

#### **API Gateway Advanced**
```yaml
api-gateway-advanced:
  build:
    context: ./api-gateway-advanced
    dockerfile: Dockerfile
  container_name: iot-api-gateway-advanced
  ports:
    - "8086:8086"
  environment:
    SPRING_PROFILES_ACTIVE: docker
    EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://service-registry:8761/eureka/
    SPRING_REDIS_HOST: redis
  depends_on:
    - redis
    - service-registry
  networks:
    - iot-platform-network
```

#### **API Router Service**
```yaml
api-router-service:
  build:
    context: ./api-router-service
    dockerfile: Dockerfile
  container_name: iot-api-router
  ports:
    - "8087:8087"
  environment:
    SPRING_PROFILES_ACTIVE: docker
    EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://service-registry:8761/eureka/
    SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/iot_platform
    SPRING_REDIS_HOST: redis
  depends_on:
    - postgres
    - redis
    - service-registry
  networks:
    - iot-platform-network
```

### Kubernetes Deployment

#### **Load Balancer Service**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: load-balancer-service
  namespace: iot-platform
spec:
  replicas: 3
  selector:
    matchLabels:
      app: load-balancer-service
  template:
    metadata:
      labels:
        app: load-balancer-service
    spec:
      containers:
      - name: load-balancer-service
        image: load-balancer-service:latest
        ports:
        - containerPort: 8085
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8085
          initialDelaySeconds: 60
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8085
          initialDelaySeconds: 30
          periodSeconds: 10
```

#### **API Gateway Advanced**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api-gateway-advanced
  namespace: iot-platform
spec:
  replicas: 3
  selector:
    matchLabels:
      app: api-gateway-advanced
  template:
    metadata:
      labels:
        app: api-gateway-advanced
    spec:
      containers:
      - name: api-gateway-advanced
        image: api-gateway-advanced:latest
        ports:
        - containerPort: 8086
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
```

#### **API Router Service**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api-router-service
  namespace: iot-platform
spec:
  replicas: 3
  selector:
    matchLabels:
      app: api-router-service
  template:
    metadata:
      labels:
        app: api-router-service
    spec:
      containers:
      - name: api-router-service
        image: api-router-service:latest
        ports:
        - containerPort: 8087
        resources:
          requests:
            memory: "1Gi"
            cpu: "500m"
          limits:
            memory: "2Gi"
            cpu: "1000m"
```

## 📊 API Endpoints

### Load Balancer Service Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/loadbalancer/pools` | GET | Get all server pools |
| `/api/loadbalancer/pools/{poolName}` | GET | Get specific pool status |
| `/api/loadbalancer/pools/{poolName}/servers` | GET | Get servers in pool |
| `/api/loadbalancer/pools/{poolName}/servers` | POST | Add server to pool |
| `/api/loadbalancer/pools/{poolName}/servers/{serverId}` | DELETE | Remove server from pool |
| `/api/loadbalancer/pools/{poolName}/servers/{serverId}/status` | PUT | Update server status |
| `/api/loadbalancer/pools/{poolName}/health-check` | POST | Trigger health check |
| `/api/loadbalancer/algorithms` | GET | Get available algorithms |
| `/api/loadbalancer/select/{poolName}` | POST | Select server using algorithm |

### API Gateway Advanced Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/devices/**` | ALL | Route to device management service |
| `/api/data/**` | ALL | Route to data processing service |
| `/api/ai/**` | ALL | Route to AI integration service |
| `/api/loadbalancer/**` | ALL | Route to load balancer service |
| `/ws/devices/**` | WebSocket | WebSocket to device management |
| `/ws/data/**` | WebSocket | WebSocket to data processing |
| `/health/**` | GET | Health check routes |
| `/admin/**` | ALL | Admin routes with authentication |
| `/public/**` | ALL | Public API routes |
| `/actuator/gateway/routes` | GET | Get gateway routes |
| `/actuator/gateway/filters` | GET | Get gateway filters |

### API Router Service Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/router/rules` | GET | Get all routing rules |
| `/api/router/rules` | POST | Create routing rule |
| `/api/router/rules/{ruleId}` | GET | Get specific rule |
| `/api/router/rules/{ruleId}` | PUT | Update routing rule |
| `/api/router/rules/{ruleId}` | DELETE | Delete routing rule |
| `/api/router/rules/{ruleId}/activate` | POST | Activate rule |
| `/api/router/rules/{ruleId}/deactivate` | POST | Deactivate rule |
| `/api/router/analysis` | GET | Get traffic analysis |
| `/api/router/performance` | GET | Get performance metrics |
| `/api/router/predictions` | GET | Get ML predictions |
| `/api/router/a-b-testing` | GET | Get A/B testing results |
| `/api/router/optimization` | POST | Trigger route optimization |

## 🔍 Monitoring & Observability

### Metrics Collection

#### **Load Balancer Metrics**
```yaml
metrics:
  - loadbalancer_requests_total
  - loadbalancer_response_time_seconds
  - loadbalancer_server_connections_active
  - loadbalancer_server_health_status
  - loadbalancer_algorithm_performance
  - loadbalancer_server_weight_distribution
```

#### **API Gateway Metrics**
```yaml
metrics:
  - gateway_requests_total
  - gateway_response_time_seconds
  - gateway_circuit_breaker_state
  - gateway_rate_limiter_requests
  - gateway_route_performance
  - gateway_filter_execution_time
```

#### **API Router Metrics**
```yaml
metrics:
  - router_requests_total
  - router_routing_rule_matches
  - router_traffic_analysis_results
  - router_ml_prediction_accuracy
  - router_a_b_testing_results
  - router_optimization_impact
```

### Health Checks

#### **Load Balancer Health**
```bash
curl http://localhost:8085/actuator/health
```

#### **API Gateway Health**
```bash
curl http://localhost:8086/actuator/health
```

#### **API Router Health**
```bash
curl http://localhost:8087/actuator/health
```

### Performance Monitoring

#### **Response Time Monitoring**
- **Load Balancer**: < 10ms (P95)
- **API Gateway**: < 50ms (P95)
- **API Router**: < 100ms (P95)

#### **Throughput Monitoring**
- **Load Balancer**: 10,000+ requests/second
- **API Gateway**: 5,000+ requests/second
- **API Router**: 2,000+ requests/second

#### **Error Rate Monitoring**
- **Target**: < 0.1% error rate
- **Alert Threshold**: > 1% error rate
- **Critical Threshold**: > 5% error rate

## 🔒 Security Configuration

### Authentication & Authorization

#### **JWT Configuration**
```yaml
jwt:
  algorithm: RS256
  expiration: 3600s
  refresh-expiration: 86400s
  issuer: iot-platform
  audience: iot-services
  key-rotation: 90 days
```

#### **OAuth2 Configuration**
```yaml
oauth2:
  provider: keycloak
  scopes: [read, write, admin]
  grant-types: [authorization_code, client_credentials]
  token-endpoint: https://auth.iot-platform.com/token
```

#### **RBAC Configuration**
```yaml
rbac:
  roles:
    - admin: [read, write, delete, admin]
    - operator: [read, write]
    - viewer: [read]
    - device: [read, write:own]
  permissions:
    - devices:read
    - devices:write
    - data:read
    - data:write
    - admin:all
```

### Rate Limiting

#### **Global Rate Limits**
```yaml
rate-limits:
  global:
    requests-per-minute: 1000
    requests-per-hour: 10000
    requests-per-day: 100000
  
  per-user:
    requests-per-minute: 100
    requests-per-hour: 1000
    requests-per-day: 10000
  
  per-endpoint:
    /api/devices: 100/min
    /api/data: 200/min
    /api/ai: 50/min
```

### SSL/TLS Configuration

#### **Certificate Management**
```yaml
ssl:
  enabled: true
  certificate-path: /etc/ssl/certs/iot-platform.crt
  private-key-path: /etc/ssl/private/iot-platform.key
  ca-certificate-path: /etc/ssl/certs/ca.crt
  cipher-suites:
    - TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384
    - TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256
  protocols:
    - TLSv1.2
    - TLSv1.3
```

## 🚀 Performance Optimization

### Load Balancing Optimization

#### **Algorithm Selection**
- **Round Robin**: Best for stateless services
- **Weighted Round Robin**: Best for services with different capacities
- **Least Connections**: Best for stateful services
- **IP Hash**: Best for session affinity
- **Least Response Time**: Best for performance optimization

#### **Health Check Optimization**
```yaml
health-check:
  interval: 30s
  timeout: 5s
  retries: 3
  success-threshold: 2
  failure-threshold: 3
  path: /actuator/health
```

### API Gateway Optimization

#### **Connection Pooling**
```yaml
connection-pool:
  max-connections: 1000
  max-connections-per-route: 100
  connection-timeout: 5000ms
  socket-timeout: 10000ms
  keep-alive: 30000ms
```

#### **Caching Configuration**
```yaml
caching:
  enabled: true
  cache-size: 10000
  ttl: 300s
  cache-headers:
    - X-Cache-Status
    - X-Cache-TTL
```

### API Router Optimization

#### **Traffic Analysis Optimization**
```yaml
traffic-analysis:
  analysis-interval: 60s
  metrics-retention: 24h
  anomaly-detection: true
  performance-thresholds:
    response-time: 1000ms
    error-rate: 5%
    throughput: 1000rps
```

#### **Machine Learning Optimization**
```yaml
machine-learning:
  model-update-interval: 1h
  prediction-window: 5m
  features:
    - response-time
    - error-rate
    - throughput
    - server-load
    - geographic-location
    - time-of-day
    - day-of-week
```

## 📚 Best Practices

### 1. **Load Balancing Best Practices**
- Use appropriate algorithms for different use cases
- Implement health checks for all servers
- Monitor server performance continuously
- Use session affinity when needed
- Implement circuit breakers for resilience

### 2. **API Gateway Best Practices**
- Implement comprehensive rate limiting
- Use circuit breakers for fault tolerance
- Implement proper authentication and authorization
- Monitor API performance continuously
- Use request/response transformation judiciously

### 3. **API Router Best Practices**
- Use intelligent routing rules
- Implement traffic analysis
- Use machine learning for optimization
- Implement A/B testing for route optimization
- Monitor routing performance continuously

### 4. **Security Best Practices**
- Implement defense in depth
- Use least privilege access
- Encrypt data at rest and in transit
- Regular security audits
- Incident response planning

### 5. **Performance Best Practices**
- Monitor performance metrics continuously
- Implement caching strategies
- Use connection pooling
- Optimize resource usage
- Regular performance testing

## 🔮 Future Enhancements

### Planned Features
- **Advanced ML Models**: More sophisticated traffic prediction
- **Geographic Load Balancing**: Enhanced location-based routing
- **Real-time Optimization**: Dynamic route optimization
- **Advanced Analytics**: Comprehensive traffic analytics
- **Multi-cloud Support**: Cross-cloud load balancing
- **Edge Computing**: Edge-based routing decisions

### Integration Opportunities
- **Service Mesh**: Istio integration
- **Advanced Monitoring**: Prometheus + Grafana
- **Security**: Advanced threat detection
- **Compliance**: GDPR, HIPAA compliance
- **Automation**: Automated scaling and optimization

This comprehensive guide provides everything needed to understand, deploy, and operate the Load Balancer, API Gateway, and API Router services in your IoT microservices platform.
