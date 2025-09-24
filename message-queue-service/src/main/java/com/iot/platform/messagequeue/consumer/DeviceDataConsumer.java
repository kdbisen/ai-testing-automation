package com.iot.platform.messagequeue.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.platform.messagequeue.model.Message;
import com.iot.platform.messagequeue.service.MessageQueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Device Data Consumer
 * 
 * Consumes device data messages from Kafka topics and processes them
 * for the IoT platform. Handles various types of device data including
 * sensor readings, status updates, and alerts.
 */
@Component
public class DeviceDataConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(DeviceDataConsumer.class);
    
    @Autowired
    private MessageQueueService messageQueueService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Consume device sensor data from Kafka topic
     * 
     * @param payload the message payload
     * @param acknowledgment the Kafka acknowledgment
     * @param headers the Kafka headers
     */
    @KafkaListener(topics = "device-sensor-data", groupId = "device-data-processor")
    public void consumeSensorData(
            @Payload String payload,
            Acknowledgment acknowledgment,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.info("Consuming sensor data from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the sensor data
            Map<String, Object> sensorData = objectMapper.readValue(payload, Map.class);
            
            // Process the sensor data
            processSensorData(sensorData);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed sensor data from topic: {}, partition: {}, offset: {}", 
                       topic, partition, offset);
            
        } catch (Exception e) {
            logger.error("Error processing sensor data from topic: {}, partition: {}, offset: {}", 
                        topic, partition, offset, e);
            
            // Handle the error - could be retry, dead letter queue, etc.
            handleProcessingError(payload, e, topic, partition, offset);
        }
    }
    
    /**
     * Consume device status updates from Kafka topic
     * 
     * @param payload the message payload
     * @param acknowledgment the Kafka acknowledgment
     * @param headers the Kafka headers
     */
    @KafkaListener(topics = "device-status-updates", groupId = "device-status-processor")
    public void consumeStatusUpdates(
            @Payload String payload,
            Acknowledgment acknowledgment,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.info("Consuming status update from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the status update
            Map<String, Object> statusUpdate = objectMapper.readValue(payload, Map.class);
            
            // Process the status update
            processStatusUpdate(statusUpdate);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed status update from topic: {}, partition: {}, offset: {}", 
                       topic, partition, offset);
            
        } catch (Exception e) {
            logger.error("Error processing status update from topic: {}, partition: {}, offset: {}", 
                        topic, partition, offset, e);
            
            // Handle the error
            handleProcessingError(payload, e, topic, partition, offset);
        }
    }
    
    /**
     * Consume device alerts from Kafka topic
     * 
     * @param payload the message payload
     * @param acknowledgment the Kafka acknowledgment
     * @param headers the Kafka headers
     */
    @KafkaListener(topics = "device-alerts", groupId = "device-alert-processor")
    public void consumeAlerts(
            @Payload String payload,
            Acknowledgment acknowledgment,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.info("Consuming alert from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the alert
            Map<String, Object> alert = objectMapper.readValue(payload, Map.class);
            
            // Process the alert
            processAlert(alert);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed alert from topic: {}, partition: {}, offset: {}", 
                       topic, partition, offset);
            
        } catch (Exception e) {
            logger.error("Error processing alert from topic: {}, partition: {}, offset: {}", 
                        topic, partition, offset, e);
            
            // Handle the error
            handleProcessingError(payload, e, topic, partition, offset);
        }
    }
    
    /**
     * Process sensor data
     * 
     * @param sensorData the sensor data to process
     */
    private void processSensorData(Map<String, Object> sensorData) {
        logger.debug("Processing sensor data: {}", sensorData);
        
        // Extract device information
        String deviceId = (String) sensorData.get("deviceId");
        String sensorType = (String) sensorData.get("sensorType");
        Object value = sensorData.get("value");
        LocalDateTime timestamp = LocalDateTime.parse((String) sensorData.get("timestamp"));
        
        // Validate the data
        if (deviceId == null || sensorType == null || value == null) {
            throw new IllegalArgumentException("Invalid sensor data: missing required fields");
        }
        
        // Process based on sensor type
        switch (sensorType.toLowerCase()) {
            case "temperature":
                processTemperatureData(deviceId, (Double) value, timestamp);
                break;
            case "humidity":
                processHumidityData(deviceId, (Double) value, timestamp);
                break;
            case "pressure":
                processPressureData(deviceId, (Double) value, timestamp);
                break;
            case "motion":
                processMotionData(deviceId, (Boolean) value, timestamp);
                break;
            default:
                logger.warn("Unknown sensor type: {}", sensorType);
        }
        
        logger.info("Successfully processed sensor data for device: {}, sensor: {}, value: {}", 
                   deviceId, sensorType, value);
    }
    
    /**
     * Process status update
     * 
     * @param statusUpdate the status update to process
     */
    private void processStatusUpdate(Map<String, Object> statusUpdate) {
        logger.debug("Processing status update: {}", statusUpdate);
        
        // Extract status information
        String deviceId = (String) statusUpdate.get("deviceId");
        String status = (String) statusUpdate.get("status");
        LocalDateTime timestamp = LocalDateTime.parse((String) statusUpdate.get("timestamp"));
        
        // Validate the data
        if (deviceId == null || status == null) {
            throw new IllegalArgumentException("Invalid status update: missing required fields");
        }
        
        // Update device status
        updateDeviceStatus(deviceId, status, timestamp);
        
        logger.info("Successfully processed status update for device: {}, status: {}", deviceId, status);
    }
    
    /**
     * Process alert
     * 
     * @param alert the alert to process
     */
    private void processAlert(Map<String, Object> alert) {
        logger.debug("Processing alert: {}", alert);
        
        // Extract alert information
        String deviceId = (String) alert.get("deviceId");
        String alertType = (String) alert.get("alertType");
        String severity = (String) alert.get("severity");
        String message = (String) alert.get("message");
        LocalDateTime timestamp = LocalDateTime.parse((String) alert.get("timestamp"));
        
        // Validate the data
        if (deviceId == null || alertType == null || severity == null || message == null) {
            throw new IllegalArgumentException("Invalid alert: missing required fields");
        }
        
        // Process the alert
        handleDeviceAlert(deviceId, alertType, severity, message, timestamp);
        
        logger.info("Successfully processed alert for device: {}, type: {}, severity: {}", 
                   deviceId, alertType, severity);
    }
    
    /**
     * Handle processing error
     * 
     * @param payload the original payload
     * @param error the error that occurred
     * @param topic the Kafka topic
     * @param partition the Kafka partition
     * @param offset the Kafka offset
     */
    private void handleProcessingError(String payload, Exception error, String topic, int partition, long offset) {
        logger.error("Handling processing error for topic: {}, partition: {}, offset: {}", 
                    topic, partition, offset, error);
        
        // Create error message
        Message errorMessage = new Message();
        errorMessage.setMessageId("error-" + System.currentTimeMillis());
        errorMessage.setTopic("processing-errors");
        errorMessage.setPayload(payload);
        errorMessage.setErrorMessage(error.getMessage());
        errorMessage.setStatus(com.iot.platform.messagequeue.model.MessageStatus.FAILED);
        
        // Store the error message
        messageQueueService.saveMessage(errorMessage);
        
        // Could also send to dead letter queue, retry, etc.
    }
    
    // Placeholder methods for actual business logic
    private void processTemperatureData(String deviceId, Double value, LocalDateTime timestamp) {
        // Implement temperature data processing
        logger.debug("Processing temperature data for device: {}, value: {}, timestamp: {}", 
                   deviceId, value, timestamp);
    }
    
    private void processHumidityData(String deviceId, Double value, LocalDateTime timestamp) {
        // Implement humidity data processing
        logger.debug("Processing humidity data for device: {}, value: {}, timestamp: {}", 
                   deviceId, value, timestamp);
    }
    
    private void processPressureData(String deviceId, Double value, LocalDateTime timestamp) {
        // Implement pressure data processing
        logger.debug("Processing pressure data for device: {}, value: {}, timestamp: {}", 
                   deviceId, value, timestamp);
    }
    
    private void processMotionData(String deviceId, Boolean value, LocalDateTime timestamp) {
        // Implement motion data processing
        logger.debug("Processing motion data for device: {}, value: {}, timestamp: {}", 
                   deviceId, value, timestamp);
    }
    
    private void updateDeviceStatus(String deviceId, String status, LocalDateTime timestamp) {
        // Implement device status update
        logger.debug("Updating device status for device: {}, status: {}, timestamp: {}", 
                   deviceId, status, timestamp);
    }
    
    private void handleDeviceAlert(String deviceId, String alertType, String severity, String message, LocalDateTime timestamp) {
        // Implement alert handling
        logger.debug("Handling device alert for device: {}, type: {}, severity: {}, message: {}, timestamp: {}", 
                   deviceId, alertType, severity, message, timestamp);
    }
}
