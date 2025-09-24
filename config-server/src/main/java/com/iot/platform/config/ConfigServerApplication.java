package com.iot.platform.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * IoT Platform Config Server Application
 * 
 * This service provides centralized configuration management for all
 * microservices in the IoT platform using Spring Cloud Config.
 * 
 * Key Features:
 * - Centralized configuration management
 * - Environment-specific configurations
 * - Dynamic configuration refresh
 * - Git-based configuration storage
 * - Service discovery integration
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableConfigServer
@EnableEurekaClient
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
