package com.iot.platform.messagequeue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Message Queue Service Application
 * 
 * This service provides message queue capabilities for the IoT platform including:
 * - Apache Kafka integration for event streaming
 * - RabbitMQ integration for message brokering
 * - Redis for caching and pub/sub
 * - Dead letter queue handling
 * - Message retry mechanisms
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class MessageQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageQueueApplication.class, args);
    }
}
