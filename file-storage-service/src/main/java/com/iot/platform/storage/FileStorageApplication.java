package com.iot.platform.storage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;

/**
 * File Storage Service Application
 * 
 * This service provides file storage capabilities for the IoT platform including:
 * - MinIO/S3 compatible object storage
 * - File upload and download APIs
 * - Image processing and optimization
 * - Document management
 * - File versioning and backup
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableEurekaClient
public class FileStorageApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileStorageApplication.class, args);
    }
}
