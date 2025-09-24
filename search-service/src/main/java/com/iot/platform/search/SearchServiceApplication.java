package com.iot.platform.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Search Service Application
 * 
 * This service provides comprehensive search capabilities for the IoT platform including:
 * - Elasticsearch integration for full-text search
 * - Device data indexing and search
 * - Real-time search analytics
 * - Advanced search queries and filters
 * - Search result ranking and relevance
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class SearchServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SearchServiceApplication.class, args);
    }
}
