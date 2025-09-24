package com.iot.platform.data.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.platform.data.model.DeviceData;
import com.iot.platform.data.service.DataProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Device Data Kafka Consumer
 * 
 * Consumes device data messages from Kafka and processes them.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class DeviceDataConsumer {

    private static final Logger logger = LoggerFactory.getLogger(DeviceDataConsumer.class);

    @Autowired
    private DataProcessingService dataProcessingService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "device-data", groupId = "data-processing-group")
    public void consumeDeviceData(@Payload String message,
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.debug("Received message from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the message
            Map<String, Object> dataMap = objectMapper.readValue(message, Map.class);
            
            // Extract device data
            DeviceData deviceData = extractDeviceData(dataMap);
            
            // Process the data
            dataProcessingService.processDeviceData(deviceData);
            
            logger.debug("Successfully processed device data for device: {}", deviceData.getDeviceId());
            
        } catch (Exception e) {
            logger.error("Error processing device data message: {}", message, e);
            // In production, you might want to send to a dead letter queue
        }
    }

    @KafkaListener(topics = "device-heartbeat", groupId = "data-processing-group")
    public void consumeDeviceHeartbeat(@Payload String message,
                                      @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                      @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                      @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.debug("Received heartbeat message from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the heartbeat message
            Map<String, Object> heartbeatMap = objectMapper.readValue(message, Map.class);
            
            String deviceId = (String) heartbeatMap.get("deviceId");
            String userId = (String) heartbeatMap.get("userId");
            LocalDateTime timestamp = LocalDateTime.now();
            
            // Process heartbeat
            dataProcessingService.processDeviceHeartbeat(deviceId, userId, timestamp);
            
            logger.debug("Successfully processed heartbeat for device: {}", deviceId);
            
        } catch (Exception e) {
            logger.error("Error processing device heartbeat message: {}", message, e);
        }
    }

    @KafkaListener(topics = "device-alerts", groupId = "data-processing-group")
    public void consumeDeviceAlerts(@Payload String message,
                                   @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                   @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                   @Header(KafkaHeaders.OFFSET) long offset) {
        
        logger.debug("Received alert message from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        
        try {
            // Parse the alert message
            Map<String, Object> alertMap = objectMapper.readValue(message, Map.class);
            
            // Process alert
            dataProcessingService.processDeviceAlert(alertMap);
            
            logger.debug("Successfully processed device alert");
            
        } catch (Exception e) {
            logger.error("Error processing device alert message: {}", message, e);
        }
    }

    private DeviceData extractDeviceData(Map<String, Object> dataMap) {
        DeviceData deviceData = new DeviceData();
        
        deviceData.setDeviceId((String) dataMap.get("deviceId"));
        deviceData.setUserId((String) dataMap.get("userId"));
        deviceData.setSensorType((String) dataMap.get("sensorType"));
        deviceData.setValue((String) dataMap.get("value"));
        deviceData.setUnit((String) dataMap.get("unit"));
        deviceData.setLocation((String) dataMap.get("location"));
        deviceData.setQuality((String) dataMap.get("quality"));
        deviceData.setDataType((String) dataMap.get("dataType"));
        
        // Parse timestamp
        Object timestampObj = dataMap.get("timestamp");
        if (timestampObj != null) {
            if (timestampObj instanceof String) {
                deviceData.setTimestamp(LocalDateTime.parse((String) timestampObj));
            } else if (timestampObj instanceof LocalDateTime) {
                deviceData.setTimestamp((LocalDateTime) timestampObj);
            } else {
                deviceData.setTimestamp(LocalDateTime.now());
            }
        } else {
            deviceData.setTimestamp(LocalDateTime.now());
        }
        
        // Parse metadata
        Object metadataObj = dataMap.get("metadata");
        if (metadataObj != null) {
            try {
                deviceData.setMetadata(objectMapper.writeValueAsString(metadataObj));
            } catch (Exception e) {
                deviceData.setMetadata(metadataObj.toString());
            }
        }
        
        return deviceData;
    }
}
