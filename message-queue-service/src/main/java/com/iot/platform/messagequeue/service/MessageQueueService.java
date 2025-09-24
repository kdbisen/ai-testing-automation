package com.iot.platform.messagequeue.service;

import com.iot.platform.messagequeue.model.Message;
import com.iot.platform.messagequeue.model.MessageStatus;
import com.iot.platform.messagequeue.repository.MessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Message Queue Service
 * 
 * Provides message queue management capabilities including:
 * - Message persistence and retrieval
 * - Status tracking and updates
 * - Retry mechanism management
 * - Dead letter queue handling
 */
@Service
public class MessageQueueService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageQueueService.class);
    
    @Autowired
    private MessageRepository messageRepository;
    
    /**
     * Save a message to the queue
     * 
     * @param message the message to save
     * @return the saved message
     */
    public Message saveMessage(Message message) {
        logger.debug("Saving message: {}", message.getMessageId());
        return messageRepository.save(message);
    }
    
    /**
     * Get a message by ID
     * 
     * @param messageId the message ID
     * @return the message if found
     */
    public Optional<Message> getMessage(String messageId) {
        return messageRepository.findByMessageId(messageId);
    }
    
    /**
     * Mark a message as processed
     * 
     * @param messageId the message ID
     */
    public void markAsProcessed(String messageId) {
        Optional<Message> messageOpt = getMessage(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();
            message.markAsProcessed();
            messageRepository.save(message);
            logger.info("Message marked as processed: {}", messageId);
        }
    }
    
    /**
     * Mark a message as failed
     * 
     * @param messageId the message ID
     * @param errorMessage the error message
     */
    public void markAsFailed(String messageId, String errorMessage) {
        Optional<Message> messageOpt = getMessage(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();
            message.markAsFailed(errorMessage);
            messageRepository.save(message);
            logger.warn("Message marked as failed: {}, error: {}", messageId, errorMessage);
        }
    }
    
    /**
     * Get messages by status
     * 
     * @param status the message status
     * @return list of messages with the given status
     */
    public List<Message> getMessagesByStatus(MessageStatus status) {
        return messageRepository.findByStatus(status);
    }
    
    /**
     * Get messages that can be retried
     * 
     * @return list of messages that can be retried
     */
    public List<Message> getRetryableMessages() {
        return messageRepository.findRetryableMessages();
    }
}
