package com.iot.platform.registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * IoT Platform Service Registry Application
 * 
 * This is the Eureka Server that provides service discovery and registration
 * for all microservices in the IoT platform.
 * 
 * Key Features:
 * - Service registration and discovery
 * - Health monitoring of registered services
 * - Load balancing information
 * - Service metadata management
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaServer
public class ServiceRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceRegistryApplication.class, args);
    }
}
