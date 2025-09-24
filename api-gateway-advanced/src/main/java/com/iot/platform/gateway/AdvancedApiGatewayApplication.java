package com.iot.platform.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Advanced API Gateway Application
 * 
 * This service provides comprehensive API Gateway capabilities for the IoT platform including:
 * - Dynamic routing and load balancing
 * - Authentication and authorization
 * - Rate limiting and throttling
 * - Request/response transformation
 * - Circuit breaker patterns
 * - Monitoring and observability
 * - Security policies and filters
 * - API versioning and management
 * - WebSocket support
 * - CORS handling
 * - Request/response logging
 * - Performance optimization
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableDiscoveryClient
public class AdvancedApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdvancedApiGatewayApplication.class, args);
    }
}
