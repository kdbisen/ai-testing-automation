package com.iot.platform.messagequeue.repository;

import com.iot.platform.messagequeue.model.Message;
import com.iot.platform.messagequeue.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Message Repository
 * 
 * Provides data access methods for Message entities
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    /**
     * Find message by message ID
     * 
     * @param messageId the message ID
     * @return the message if found
     */
    Optional<Message> findByMessageId(String messageId);
    
    /**
     * Find messages by status
     * 
     * @param status the message status
     * @return list of messages with the given status
     */
    List<Message> findByStatus(MessageStatus status);
    
    /**
     * Find messages by topic
     * 
     * @param topic the topic
     * @return list of messages for the topic
     */
    List<Message> findByTopic(String topic);
    
    /**
     * Find retryable messages (failed or pending with retry count < max retries)
     * 
     * @return list of retryable messages
     */
    @Query("SELECT m FROM Message m WHERE m.status IN ('FAILED', 'PENDING') AND m.retryCount < m.maxRetries")
    List<Message> findRetryableMessages();
    
    /**
     * Find expired messages
     * 
     * @return list of expired messages
     */
    @Query("SELECT m FROM Message m WHERE m.expiresAt IS NOT NULL AND m.expiresAt < CURRENT_TIMESTAMP")
    List<Message> findExpiredMessages();
    
    /**
     * Find messages by correlation ID
     * 
     * @param correlationId the correlation ID
     * @return list of messages with the correlation ID
     */
    List<Message> findByCorrelationId(String correlationId);
}
