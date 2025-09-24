package com.iot.platform.device;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * IoT Platform Device Management Service Application
 * 
 * This service manages IoT devices including registration, configuration,
 * status monitoring, and lifecycle management.
 * 
 * Key Features:
 * - Device registration and onboarding
 * - Device configuration management
 * - Device status monitoring
 * - Device metadata management
 * - Device grouping and organization
 * - Device firmware management
 * - Device connectivity management
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableCaching
@EnableJpaAuditing
public class DeviceManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeviceManagementApplication.class, args);
    }
}
