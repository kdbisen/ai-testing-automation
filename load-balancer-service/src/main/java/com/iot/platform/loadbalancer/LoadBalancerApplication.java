package com.iot.platform.loadbalancer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;

/**
 * Load Balancer Service Application
 * 
 * This service provides advanced load balancing capabilities for the IoT platform including:
 * - Multiple load balancing algorithms (Round Robin, Weighted Round Robin, Least Connections, IP Hash)
 * - Health checks and circuit breaker patterns
 * - Session affinity and sticky sessions
 * - Dynamic server discovery and registration
 * - Performance monitoring and metrics
 * - SSL termination and security
 * - Rate limiting and traffic shaping
 * - Geographic load balancing
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableDiscoveryClient
@LoadBalancerClients({
    @LoadBalancerClient(name = "device-management-service", configuration = DeviceManagementLoadBalancerConfig.class),
    @LoadBalancerClient(name = "data-processing-service", configuration = DataProcessingLoadBalancerConfig.class),
    @LoadBalancerClient(name = "ai-integration-service", configuration = AIIntegrationLoadBalancerConfig.class)
})
public class LoadBalancerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoadBalancerApplication.class, args);
    }
}
