package com.iot.platform.edge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Edge Computing Service Application
 * 
 * This service provides edge computing capabilities for the IoT platform including:
 * - MQTT communication with IoT devices
 * - Local data processing and filtering
 * - Edge-to-cloud synchronization
 * - Offline capability and data buffering
 * - Real-time device management
 * - Edge analytics and decision making
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class EdgeComputingApplication {

    public static void main(String[] args) {
        SpringApplication.run(EdgeComputingApplication.class, args);
    }
}
