package com.iot.platform.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * IoT Platform API Gateway Application
 * 
 * This service acts as the single entry point for all client requests
 * to the IoT platform microservices.
 * 
 * Key Features:
 * - Request routing to appropriate microservices
 * - Load balancing across service instances
 * - Circuit breaker pattern implementation
 * - Rate limiting and throttling
 * - Authentication and authorization
 * - Request/response transformation
 * - CORS handling
 * - Monitoring and metrics
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
