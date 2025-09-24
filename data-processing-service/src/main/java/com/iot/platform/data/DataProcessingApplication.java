package com.iot.platform.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * IoT Platform Data Processing Service Application
 * 
 * This service handles real-time data processing, analytics, and storage
 * for IoT devices in the platform.
 * 
 * Key Features:
 * - Real-time data ingestion from IoT devices
 * - Data validation and transformation
 * - Time-series data storage and retrieval
 * - Data analytics and aggregation
 * - Real-time alerts and notifications
 * - Data export and reporting
 * - Data visualization support
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
@EnableAsync
@EnableScheduling
public class DataProcessingApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataProcessingApplication.class, args);
    }
}
