package com.iot.platform.router;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Router Service Application
 * 
 * This service provides intelligent API routing capabilities for the IoT platform including:
 * - Dynamic routing based on traffic patterns
 * - Intelligent load balancing with ML algorithms
 * - Traffic analysis and optimization
 * - Route performance monitoring
 * - Automatic failover and recovery
 * - Geographic routing
 * - Content-based routing
 * - API versioning and compatibility
 * - Real-time route optimization
 * - Predictive routing based on historical data
 * - A/B testing for route optimization
 * - Circuit breaker patterns
 * - Rate limiting and throttling
 * - Security routing and filtering
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableDiscoveryClient
public class ApiRouterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiRouterApplication.class, args);
    }
}
