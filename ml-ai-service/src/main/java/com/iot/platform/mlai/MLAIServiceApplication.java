package com.iot.platform.mlai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * ML/AI Service Application
 * 
 * This service provides machine learning and AI capabilities for the IoT platform including:
 * - Predictive maintenance using sensor data
 * - Anomaly detection for device behavior
 * - Image recognition for IoT devices
 * - Time series forecasting
 * - Natural language processing for IoT logs
 * - Real-time ML model inference
 * - Model training and deployment pipeline
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
@EnableKafka
public class MLAIServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MLAIServiceApplication.class, args);
    }
}
