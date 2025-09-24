package com.iot.platform.device.saga;

import com.iot.platform.device.model.Device;
import com.iot.platform.device.model.DeviceStatus;
import com.iot.platform.device.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Device Registration Saga
 * 
 * Implements the Saga pattern for distributed transactions in device registration.
 * This demonstrates how to handle complex business processes across multiple services
 * without using traditional distributed transactions.
 * 
 * Saga Pattern Benefits:
 * - Maintains data consistency across services
 * - Provides compensation mechanisms for rollback
 * - Enables long-running business processes
 * - Avoids distributed transaction locks
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class DeviceRegistrationSaga {

    private static final Logger logger = LoggerFactory.getLogger(DeviceRegistrationSaga.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private SagaOrchestrator sagaOrchestrator;

    /**
     * Start the device registration saga
     */
    public String startDeviceRegistration(Device device) {
        String sagaId = UUID.randomUUID().toString();
        
        logger.info("Starting device registration saga: {} for device: {}", sagaId, device.getDeviceId());
        
        try {
            // Step 1: Validate device
            DeviceValidationStep validationStep = new DeviceValidationStep(sagaId, device);
            sagaOrchestrator.executeStep(validationStep);
            
            // Step 2: Create device record
            DeviceCreationStep creationStep = new DeviceCreationStep(sagaId, device);
            sagaOrchestrator.executeStep(creationStep);
            
            // Step 3: Configure device
            DeviceConfigurationStep configStep = new DeviceConfigurationStep(sagaId, device);
            sagaOrchestrator.executeStep(configStep);
            
            // Step 4: Activate device
            DeviceActivationStep activationStep = new DeviceActivationStep(sagaId, device);
            sagaOrchestrator.executeStep(activationStep);
            
            logger.info("Device registration saga completed successfully: {}", sagaId);
            return sagaId;
            
        } catch (Exception e) {
            logger.error("Device registration saga failed: {}", sagaId, e);
            compensate(sagaId);
            throw new RuntimeException("Device registration failed", e);
        }
    }

    /**
     * Compensate for failed saga steps
     */
    private void compensate(String sagaId) {
        logger.info("Starting compensation for saga: {}", sagaId);
        
        try {
            // Get saga steps in reverse order
            SagaContext context = sagaOrchestrator.getSagaContext(sagaId);
            
            // Compensate in reverse order
            for (SagaStep step : context.getSteps().reversed()) {
                try {
                    step.compensate();
                    logger.info("Compensated step: {} for saga: {}", step.getClass().getSimpleName(), sagaId);
                } catch (Exception e) {
                    logger.error("Failed to compensate step: {} for saga: {}", step.getClass().getSimpleName(), sagaId, e);
                }
            }
            
        } catch (Exception e) {
            logger.error("Compensation failed for saga: {}", sagaId, e);
        }
    }

    /**
     * Device Validation Step
     */
    public static class DeviceValidationStep implements SagaStep {
        private final String sagaId;
        private final Device device;
        private boolean executed = false;

        public DeviceValidationStep(String sagaId, Device device) {
            this.sagaId = sagaId;
            this.device = device;
        }

        @Override
        public void execute() {
            logger.info("Executing device validation step for saga: {}", sagaId);
            
            // Validate device data
            if (device.getDeviceId() == null || device.getDeviceId().trim().isEmpty()) {
                throw new IllegalArgumentException("Device ID is required");
            }
            
            if (device.getName() == null || device.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("Device name is required");
            }
            
            if (device.getUserId() == null || device.getUserId().trim().isEmpty()) {
                throw new IllegalArgumentException("User ID is required");
            }
            
            // Check if device already exists
            // This would typically call another service
            
            executed = true;
            logger.info("Device validation step completed for saga: {}", sagaId);
        }

        @Override
        public void compensate() {
            if (executed) {
                logger.info("Compensating device validation step for saga: {}", sagaId);
                // No compensation needed for validation
            }
        }

        @Override
        public String getSagaId() {
            return sagaId;
        }
    }

    /**
     * Device Creation Step
     */
    public static class DeviceCreationStep implements SagaStep {
        private final String sagaId;
        private final Device device;
        private boolean executed = false;
        private Long createdDeviceId;

        public DeviceCreationStep(String sagaId, Device device) {
            this.sagaId = sagaId;
            this.device = device;
        }

        @Override
        public void execute() {
            logger.info("Executing device creation step for saga: {}", sagaId);
            
            // Create device record
            device.setStatus(DeviceStatus.OFFLINE);
            device.setCreatedDate(LocalDateTime.now());
            device.setLastModifiedDate(LocalDateTime.now());
            
            // This would typically call the device service
            // Device createdDevice = deviceService.registerDevice(device);
            // createdDeviceId = createdDevice.getId();
            
            executed = true;
            logger.info("Device creation step completed for saga: {}", sagaId);
        }

        @Override
        public void compensate() {
            if (executed && createdDeviceId != null) {
                logger.info("Compensating device creation step for saga: {}", sagaId);
                // Delete the created device
                // deviceService.deleteDevice(createdDeviceId);
            }
        }

        @Override
        public String getSagaId() {
            return sagaId;
        }
    }

    /**
     * Device Configuration Step
     */
    public static class DeviceConfigurationStep implements SagaStep {
        private final String sagaId;
        private final Device device;
        private boolean executed = false;

        public DeviceConfigurationStep(String sagaId, Device device) {
            this.sagaId = sagaId;
            this.device = device;
        }

        @Override
        public void execute() {
            logger.info("Executing device configuration step for saga: {}", sagaId);
            
            // Configure device settings
            // This would typically call a configuration service
            
            executed = true;
            logger.info("Device configuration step completed for saga: {}", sagaId);
        }

        @Override
        public void compensate() {
            if (executed) {
                logger.info("Compensating device configuration step for saga: {}", sagaId);
                // Reset device configuration
            }
        }

        @Override
        public String getSagaId() {
            return sagaId;
        }
    }

    /**
     * Device Activation Step
     */
    public static class DeviceActivationStep implements SagaStep {
        private final String sagaId;
        private final Device device;
        private boolean executed = false;

        public DeviceActivationStep(String sagaId, Device device) {
            this.sagaId = sagaId;
            this.device = device;
        }

        @Override
        public void execute() {
            logger.info("Executing device activation step for saga: {}", sagaId);
            
            // Activate device
            device.setStatus(DeviceStatus.ONLINE);
            device.setLastHeartbeat(LocalDateTime.now());
            
            // This would typically call an activation service
            
            executed = true;
            logger.info("Device activation step completed for saga: {}", sagaId);
        }

        @Override
        public void compensate() {
            if (executed) {
                logger.info("Compensating device activation step for saga: {}", sagaId);
                // Deactivate device
                device.setStatus(DeviceStatus.OFFLINE);
            }
        }

        @Override
        public String getSagaId() {
            return sagaId;
        }
    }
}
