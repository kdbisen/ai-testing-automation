package com.iot.platform.messagequeue.service;

import com.iot.platform.messagequeue.model.Message;
import com.iot.platform.messagequeue.model.MessagePriority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Message Service
 * 
 * Provides Kafka-based message publishing and consumption capabilities
 * for the IoT platform with support for different topics and priorities.
 */
@Service
public class KafkaMessageService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaMessageService.class);
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    @Autowired
    private MessageQueueService messageQueueService;
    
    /**
     * Publish a message to Kafka topic
     * 
     * @param topic the Kafka topic
     * @param message the message to publish
     * @return CompletableFuture with send result
     */
    public CompletableFuture<SendResult<String, String>> publishMessage(String topic, Message message) {
        logger.info("Publishing message to Kafka topic: {}, messageId: {}", topic, message.getMessageId());
        
        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, message.getMessageId(), message.getPayload());
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("Message published successfully to topic: {}, messageId: {}, offset: {}", 
                               topic, message.getMessageId(), result.getRecordMetadata().offset());
                    messageQueueService.markAsProcessed(message.getMessageId());
                } else {
                    logger.error("Failed to publish message to topic: {}, messageId: {}", 
                                topic, message.getMessageId(), ex);
                    messageQueueService.markAsFailed(message.getMessageId(), ex.getMessage());
                }
            });
            
            return future;
            
        } catch (Exception e) {
            logger.error("Error publishing message to Kafka topic: {}, messageId: {}", 
                        topic, message.getMessageId(), e);
            messageQueueService.markAsFailed(message.getMessageId(), e.getMessage());
            throw new RuntimeException("Failed to publish message to Kafka", e);
        }
    }
    
    /**
     * Publish a high-priority message to Kafka topic
     * 
     * @param topic the Kafka topic
     * @param message the message to publish
     * @return CompletableFuture with send result
     */
    public CompletableFuture<SendResult<String, String>> publishHighPriorityMessage(String topic, Message message) {
        logger.info("Publishing high-priority message to Kafka topic: {}, messageId: {}", 
                   topic, message.getMessageId());
        
        // Set high priority
        message.setPriority(MessagePriority.HIGH);
        
        return publishMessage(topic, message);
    }
    
    /**
     * Publish a critical message to Kafka topic
     * 
     * @param topic the Kafka topic
     * @param message the message to publish
     * @return CompletableFuture with send result
     */
    public CompletableFuture<SendResult<String, String>> publishCriticalMessage(String topic, Message message) {
        logger.info("Publishing critical message to Kafka topic: {}, messageId: {}", 
                   topic, message.getMessageId());
        
        // Set critical priority
        message.setPriority(MessagePriority.CRITICAL);
        
        return publishMessage(topic, message);
    }
    
    /**
     * Publish a batch of messages to Kafka topic
     * 
     * @param topic the Kafka topic
     * @param messages the messages to publish
     * @return CompletableFuture with send results
     */
    public CompletableFuture<SendResult<String, String>[]> publishBatchMessages(String topic, java.util.List<Message> messages) {
        logger.info("Publishing batch of {} messages to Kafka topic: {}", messages.size(), topic);
        
        CompletableFuture<SendResult<String, String>>[] futures = new CompletableFuture[messages.size()];
        
        for (int i = 0; i < messages.size(); i++) {
            Message message = messages.get(i);
            futures[i] = publishMessage(topic, message);
        }
        
        return CompletableFuture.allOf(futures)
                .thenApply(v -> java.util.Arrays.stream(futures)
                        .map(CompletableFuture::join)
                        .toArray(SendResult[]::new));
    }
    
    /**
     * Publish message with custom partition key
     * 
     * @param topic the Kafka topic
     * @param partitionKey the partition key
     * @param message the message to publish
     * @return CompletableFuture with send result
     */
    public CompletableFuture<SendResult<String, String>> publishMessageWithPartitionKey(
            String topic, String partitionKey, Message message) {
        
        logger.info("Publishing message with partition key to Kafka topic: {}, partitionKey: {}, messageId: {}", 
                   topic, partitionKey, message.getMessageId());
        
        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, partitionKey, message.getPayload());
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("Message published successfully to topic: {}, partitionKey: {}, messageId: {}, offset: {}", 
                               topic, partitionKey, message.getMessageId(), result.getRecordMetadata().offset());
                    messageQueueService.markAsProcessed(message.getMessageId());
                } else {
                    logger.error("Failed to publish message to topic: {}, partitionKey: {}, messageId: {}", 
                                topic, partitionKey, message.getMessageId(), ex);
                    messageQueueService.markAsFailed(message.getMessageId(), ex.getMessage());
                }
            });
            
            return future;
            
        } catch (Exception e) {
            logger.error("Error publishing message with partition key to Kafka topic: {}, partitionKey: {}, messageId: {}", 
                        topic, partitionKey, message.getMessageId(), e);
            messageQueueService.markAsFailed(message.getMessageId(), e.getMessage());
            throw new RuntimeException("Failed to publish message to Kafka", e);
        }
    }
    
    /**
     * Get Kafka template for advanced operations
     * 
     * @return KafkaTemplate instance
     */
    public KafkaTemplate<String, String> getKafkaTemplate() {
        return kafkaTemplate;
    }
}
