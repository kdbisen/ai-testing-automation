package com.iot.platform.lock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * Distributed Lock Service Application
 * 
 * This service provides distributed locking capabilities for the IoT platform including:
 * - Redis-based distributed locks
 * - Zookeeper coordination service
 * - Leader election service
 * - Consensus algorithm implementation
 * - Resource locking and synchronization
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
public class DistributedLockApplication {

    public static void main(String[] args) {
        SpringApplication.run(DistributedLockApplication.class, args);
    }
}
