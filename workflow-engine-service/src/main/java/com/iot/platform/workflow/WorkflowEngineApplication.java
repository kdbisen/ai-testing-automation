package com.iot.platform.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * Workflow Engine Service Application
 * 
 * This service provides business process management capabilities for the IoT platform including:
 * - Camunda BPM integration
 * - Business process orchestration
 * - Task management and assignment
 * - Workflow automation
 * - Process monitoring and analytics
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
public class WorkflowEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkflowEngineApplication.class, args);
    }
}
