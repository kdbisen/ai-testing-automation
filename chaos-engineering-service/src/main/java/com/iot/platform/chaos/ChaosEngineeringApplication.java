package com.iot.platform.chaos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Chaos Engineering Service Application
 * 
 * This service provides chaos engineering capabilities for the IoT platform including:
 * - Chaos Monkey integration for random failures
 * - Kubernetes pod manipulation for infrastructure chaos
 * - Network latency and packet loss simulation
 * - Database connection failure simulation
 * - Memory and CPU stress testing
 * - Chaos experiment orchestration and monitoring
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class ChaosEngineeringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChaosEngineeringApplication.class, args);
    }
}
