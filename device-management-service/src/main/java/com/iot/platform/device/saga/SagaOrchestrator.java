package com.iot.platform.device.saga;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Saga Orchestrator
 * 
 * Manages the execution of saga steps and maintains saga context.
 * This is a simplified implementation for demonstration purposes.
 * In production, you would use a more sophisticated saga orchestration framework.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class SagaOrchestrator {

    private static final Logger logger = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final ConcurrentMap<String, SagaContext> sagaContexts = new ConcurrentHashMap<>();

    /**
     * Execute a saga step
     */
    public void executeStep(SagaStep step) throws Exception {
        String sagaId = step.getSagaId();
        
        logger.info("Executing saga step: {} for saga: {}", step.getClass().getSimpleName(), sagaId);
        
        try {
            // Get or create saga context
            SagaContext context = sagaContexts.computeIfAbsent(sagaId, k -> new SagaContext(sagaId));
            
            // Execute the step
            step.execute();
            
            // Add step to context
            context.addStep(step);
            
            logger.info("Saga step executed successfully: {} for saga: {}", step.getClass().getSimpleName(), sagaId);
            
        } catch (Exception e) {
            logger.error("Saga step execution failed: {} for saga: {}", step.getClass().getSimpleName(), sagaId, e);
            throw e;
        }
    }

    /**
     * Get saga context
     */
    public SagaContext getSagaContext(String sagaId) {
        return sagaContexts.get(sagaId);
    }

    /**
     * Complete saga
     */
    public void completeSaga(String sagaId) {
        logger.info("Completing saga: {}", sagaId);
        sagaContexts.remove(sagaId);
    }

    /**
     * Saga Context
     */
    public static class SagaContext {
        private final String sagaId;
        private final List<SagaStep> steps;
        private final long startTime;

        public SagaContext(String sagaId) {
            this.sagaId = sagaId;
            this.steps = new ArrayList<>();
            this.startTime = System.currentTimeMillis();
        }

        public void addStep(SagaStep step) {
            steps.add(step);
        }

        public String getSagaId() {
            return sagaId;
        }

        public List<SagaStep> getSteps() {
            return new ArrayList<>(steps);
        }

        public long getStartTime() {
            return startTime;
        }

        public long getDuration() {
            return System.currentTimeMillis() - startTime;
        }
    }
}
