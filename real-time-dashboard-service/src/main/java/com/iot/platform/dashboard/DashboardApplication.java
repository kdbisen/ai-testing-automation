package com.iot.platform.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Real-time Dashboard Service Application
 * 
 * This service provides real-time dashboard capabilities for the IoT platform including:
 * - WebSocket-based real-time updates
 * - Live data streaming from Kafka
 * - Dashboard API endpoints
 * - Real-time device monitoring
 * - Performance metrics visualization
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class DashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardApplication.class, args);
    }
}
