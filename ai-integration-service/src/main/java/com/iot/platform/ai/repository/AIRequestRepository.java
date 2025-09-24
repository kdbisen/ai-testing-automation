package com.iot.platform.ai.repository;

import com.iot.platform.ai.model.AIRequest;
import com.iot.platform.ai.model.AIProvider;
import com.iot.platform.ai.model.AIRequestStatus;
import com.iot.platform.ai.model.AIRequestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AI Request Repository
 * 
 * Provides data access methods for AI Request entities
 */
@Repository
public interface AIRequestRepository extends JpaRepository<AIRequest, Long> {
    
    /**
     * Find AI request by request ID
     * 
     * @param requestId the request ID
     * @return the AI request if found
     */
    Optional<AIRequest> findByRequestId(String requestId);
    
    /**
     * Find AI requests by user ID
     * 
     * @param userId the user ID
     * @return list of AI requests for the user
     */
    List<AIRequest> findByUserId(String userId);
    
    /**
     * Find AI requests by status
     * 
     * @param status the request status
     * @return list of AI requests with the given status
     */
    List<AIRequest> findByStatus(AIRequestStatus status);
    
    /**
     * Find AI requests by AI provider
     * 
     * @param aiProvider the AI provider
     * @return list of AI requests for the provider
     */
    List<AIRequest> findByAiProvider(AIProvider aiProvider);
    
    /**
     * Find AI requests by request type
     * 
     * @param requestType the request type
     * @return list of AI requests of the given type
     */
    List<AIRequest> findByRequestType(AIRequestType requestType);
    
    /**
     * Find AI requests by session ID
     * 
     * @param sessionId the session ID
     * @return list of AI requests in the session
     */
    List<AIRequest> findBySessionId(String sessionId);
    
    /**
     * Find AI requests by conversation ID
     * 
     * @param conversationId the conversation ID
     * @return list of AI requests in the conversation
     */
    List<AIRequest> findByConversationId(String conversationId);
    
    /**
     * Find AI requests created after a specific date
     * 
     * @param date the date
     * @return list of AI requests created after the date
     */
    List<AIRequest> findByCreatedAtAfter(LocalDateTime date);
    
    /**
     * Find AI requests created between two dates
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of AI requests created between the dates
     */
    List<AIRequest> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find AI requests by user ID and status
     * 
     * @param userId the user ID
     * @param status the request status
     * @return list of AI requests for the user with the given status
     */
    List<AIRequest> findByUserIdAndStatus(String userId, AIRequestStatus status);
    
    /**
     * Find AI requests by user ID and AI provider
     * 
     * @param userId the user ID
     * @param aiProvider the AI provider
     * @return list of AI requests for the user with the given provider
     */
    List<AIRequest> findByUserIdAndAiProvider(String userId, AIProvider aiProvider);
    
    /**
     * Find failed AI requests that can be retried
     * 
     * @return list of failed AI requests
     */
    @Query("SELECT r FROM AIRequest r WHERE r.status = 'FAILED' AND r.createdAt > :retryAfter")
    List<AIRequest> findRetryableRequests(LocalDateTime retryAfter);
    
    /**
     * Find AI requests with high cost
     * 
     * @param minCost the minimum cost threshold
     * @return list of AI requests with cost above threshold
     */
    @Query("SELECT r FROM AIRequest r WHERE r.cost > :minCost")
    List<AIRequest> findHighCostRequests(Double minCost);
    
    /**
     * Find AI requests with high latency
     * 
     * @param minLatencyMs the minimum latency threshold in milliseconds
     * @return list of AI requests with latency above threshold
     */
    @Query("SELECT r FROM AIRequest r WHERE r.latencyMs > :minLatencyMs")
    List<AIRequest> findHighLatencyRequests(Long minLatencyMs);
    
    /**
     * Count AI requests by status
     * 
     * @param status the request status
     * @return count of AI requests with the given status
     */
    long countByStatus(AIRequestStatus status);
    
    /**
     * Count AI requests by AI provider
     * 
     * @param aiProvider the AI provider
     * @return count of AI requests for the provider
     */
    long countByAiProvider(AIProvider aiProvider);
    
    /**
     * Count AI requests by user ID
     * 
     * @param userId the user ID
     * @return count of AI requests for the user
     */
    long countByUserId(String userId);
    
    /**
     * Calculate total cost for a user
     * 
     * @param userId the user ID
     * @return total cost for the user
     */
    @Query("SELECT COALESCE(SUM(r.cost), 0) FROM AIRequest r WHERE r.userId = :userId")
    Double calculateTotalCostByUserId(String userId);
    
    /**
     * Calculate total tokens used for a user
     * 
     * @param userId the user ID
     * @return total tokens used by the user
     */
    @Query("SELECT COALESCE(SUM(r.tokensUsed), 0) FROM AIRequest r WHERE r.userId = :userId")
    Long calculateTotalTokensByUserId(String userId);
    
    /**
     * Find most used AI providers
     * 
     * @return list of AI providers with usage counts
     */
    @Query("SELECT r.aiProvider, COUNT(r) FROM AIRequest r GROUP BY r.aiProvider ORDER BY COUNT(r) DESC")
    List<Object[]> findMostUsedProviders();
    
    /**
     * Find most used request types
     * 
     * @return list of request types with usage counts
     */
    @Query("SELECT r.requestType, COUNT(r) FROM AIRequest r GROUP BY r.requestType ORDER BY COUNT(r) DESC")
    List<Object[]> findMostUsedRequestTypes();
}
