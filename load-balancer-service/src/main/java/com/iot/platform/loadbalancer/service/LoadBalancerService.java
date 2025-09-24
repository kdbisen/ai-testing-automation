package com.iot.platform.loadbalancer.service;

import com.iot.platform.loadbalancer.model.BackendServer;
import com.iot.platform.loadbalancer.model.LoadBalancerAlgorithm;
import com.iot.platform.loadbalancer.model.ServerStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Load Balancer Service
 * 
 * Provides advanced load balancing capabilities with multiple algorithms,
 * health checks, and performance monitoring.
 */
@Service
public class LoadBalancerService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadBalancerService.class);
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    // In-memory storage for demo purposes (in production, use database)
    private final Map<String, List<BackendServer>> serverPools = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> roundRobinCounters = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Integer>> connectionCounts = new ConcurrentHashMap<>();
    
    /**
     * Select backend server using specified algorithm
     * 
     * @param poolName the server pool name
     * @param algorithm the load balancing algorithm
     * @param clientIp the client IP for IP hash algorithm
     * @param requestUrl the request URL for URL hash algorithm
     * @return selected backend server
     */
    public Mono<BackendServer> selectServer(String poolName, LoadBalancerAlgorithm algorithm, 
                                           String clientIp, String requestUrl) {
        logger.debug("Selecting server for pool: {} using algorithm: {}", poolName, algorithm);
        
        List<BackendServer> servers = serverPools.get(poolName);
        if (servers == null || servers.isEmpty()) {
            logger.warn("No servers available in pool: {}", poolName);
            return Mono.error(new RuntimeException("No servers available in pool: " + poolName));
        }
        
        List<BackendServer> availableServers = servers.stream()
                .filter(BackendServer::isAvailable)
                .collect(Collectors.toList());
        
        if (availableServers.isEmpty()) {
            logger.warn("No available servers in pool: {}", poolName);
            return Mono.error(new RuntimeException("No available servers in pool: " + poolName));
        }
        
        BackendServer selectedServer = selectServerByAlgorithm(availableServers, algorithm, clientIp, requestUrl);
        
        if (selectedServer != null) {
            selectedServer.incrementConnections();
            logger.debug("Selected server: {} for pool: {}", selectedServer.getServerId(), poolName);
            return Mono.just(selectedServer);
        }
        
        return Mono.error(new RuntimeException("Failed to select server for pool: " + poolName));
    }
    
    /**
     * Select server using specific algorithm
     */
    private BackendServer selectServerByAlgorithm(List<BackendServer> servers, 
                                                LoadBalancerAlgorithm algorithm, 
                                                String clientIp, String requestUrl) {
        switch (algorithm) {
            case ROUND_ROBIN:
                return selectRoundRobin(servers);
            case WEIGHTED_ROUND_ROBIN:
                return selectWeightedRoundRobin(servers);
            case LEAST_CONNECTIONS:
                return selectLeastConnections(servers);
            case WEIGHTED_LEAST_CONNECTIONS:
                return selectWeightedLeastConnections(servers);
            case IP_HASH:
                return selectIPHash(servers, clientIp);
            case URL_HASH:
                return selectURLHash(servers, requestUrl);
            case RANDOM:
                return selectRandom(servers);
            case LEAST_RESPONSE_TIME:
                return selectLeastResponseTime(servers);
            case GEOGRAPHIC:
                return selectGeographic(servers, clientIp);
            default:
                return selectRoundRobin(servers);
        }
    }
    
    /**
     * Round Robin selection
     */
    private BackendServer selectRoundRobin(List<BackendServer> servers) {
        String poolName = servers.get(0).getHost(); // Use host as pool identifier
        AtomicInteger counter = roundRobinCounters.computeIfAbsent(poolName, k -> new AtomicInteger(0));
        int index = counter.getAndIncrement() % servers.size();
        return servers.get(index);
    }
    
    /**
     * Weighted Round Robin selection
     */
    private BackendServer selectWeightedRoundRobin(List<BackendServer> servers) {
        int totalWeight = servers.stream().mapToInt(BackendServer::getWeight).sum();
        if (totalWeight == 0) {
            return selectRoundRobin(servers);
        }
        
        Random random = new Random();
        int randomWeight = random.nextInt(totalWeight);
        
        int currentWeight = 0;
        for (BackendServer server : servers) {
            currentWeight += server.getWeight();
            if (randomWeight < currentWeight) {
                return server;
            }
        }
        
        return servers.get(0); // Fallback
    }
    
    /**
     * Least Connections selection
     */
    private BackendServer selectLeastConnections(List<BackendServer> servers) {
        return servers.stream()
                .min(Comparator.comparing(BackendServer::getCurrentConnections))
                .orElse(servers.get(0));
    }
    
    /**
     * Weighted Least Connections selection
     */
    private BackendServer selectWeightedLeastConnections(List<BackendServer> servers) {
        return servers.stream()
                .min(Comparator.comparing(server -> 
                    (double) server.getCurrentConnections() / server.getWeight()))
                .orElse(servers.get(0));
    }
    
    /**
     * IP Hash selection
     */
    private BackendServer selectIPHash(List<BackendServer> servers, String clientIp) {
        if (clientIp == null) {
            return selectRoundRobin(servers);
        }
        
        int hash = Math.abs(clientIp.hashCode());
        int index = hash % servers.size();
        return servers.get(index);
    }
    
    /**
     * URL Hash selection
     */
    private BackendServer selectURLHash(List<BackendServer> servers, String requestUrl) {
        if (requestUrl == null) {
            return selectRoundRobin(servers);
        }
        
        int hash = Math.abs(requestUrl.hashCode());
        int index = hash % servers.size();
        return servers.get(index);
    }
    
    /**
     * Random selection
     */
    private BackendServer selectRandom(List<BackendServer> servers) {
        Random random = new Random();
        int index = random.nextInt(servers.size());
        return servers.get(index);
    }
    
    /**
     * Least Response Time selection
     */
    private BackendServer selectLeastResponseTime(List<BackendServer> servers) {
        return servers.stream()
                .min(Comparator.comparing(BackendServer::getResponseTimeAvg))
                .orElse(servers.get(0));
    }
    
    /**
     * Geographic selection (simplified)
     */
    private BackendServer selectGeographic(List<BackendServer> servers, String clientIp) {
        // Simplified geographic selection based on IP ranges
        // In production, use GeoIP database
        if (clientIp == null) {
            return selectRoundRobin(servers);
        }
        
        // Simple logic: use IP hash for now
        return selectIPHash(servers, clientIp);
    }
    
    /**
     * Add server to pool
     */
    public void addServer(String poolName, BackendServer server) {
        logger.info("Adding server: {} to pool: {}", server.getServerId(), poolName);
        
        serverPools.computeIfAbsent(poolName, k -> new ArrayList<>()).add(server);
        connectionCounts.computeIfAbsent(poolName, k -> new ConcurrentHashMap<>())
                .put(server.getServerId(), 0);
    }
    
    /**
     * Remove server from pool
     */
    public void removeServer(String poolName, String serverId) {
        logger.info("Removing server: {} from pool: {}", serverId, poolName);
        
        List<BackendServer> servers = serverPools.get(poolName);
        if (servers != null) {
            servers.removeIf(server -> server.getServerId().equals(serverId));
        }
        
        Map<String, Integer> connections = connectionCounts.get(poolName);
        if (connections != null) {
            connections.remove(serverId);
        }
    }
    
    /**
     * Update server status
     */
    public void updateServerStatus(String poolName, String serverId, ServerStatus status) {
        logger.info("Updating server: {} status to: {} in pool: {}", serverId, status, poolName);
        
        List<BackendServer> servers = serverPools.get(poolName);
        if (servers != null) {
            servers.stream()
                    .filter(server -> server.getServerId().equals(serverId))
                    .findFirst()
                    .ifPresent(server -> server.setStatus(status));
        }
    }
    
    /**
     * Get server pool status
     */
    public Map<String, Object> getPoolStatus(String poolName) {
        List<BackendServer> servers = serverPools.get(poolName);
        if (servers == null) {
            return Map.of("error", "Pool not found: " + poolName);
        }
        
        Map<String, Object> status = new HashMap<>();
        status.put("poolName", poolName);
        status.put("totalServers", servers.size());
        status.put("activeServers", servers.stream().mapToInt(s -> s.getStatus() == ServerStatus.ACTIVE ? 1 : 0).sum());
        status.put("totalConnections", servers.stream().mapToInt(BackendServer::getCurrentConnections).sum());
        status.put("servers", servers.stream().map(this::serverToMap).collect(Collectors.toList()));
        
        return status;
    }
    
    /**
     * Convert server to map for JSON response
     */
    private Map<String, Object> serverToMap(BackendServer server) {
        Map<String, Object> map = new HashMap<>();
        map.put("serverId", server.getServerId());
        map.put("host", server.getHost());
        map.put("port", server.getPort());
        map.put("status", server.getStatus().name());
        map.put("weight", server.getWeight());
        map.put("currentConnections", server.getCurrentConnections());
        map.put("maxConnections", server.getMaxConnections());
        map.put("responseTimeAvg", server.getResponseTimeAvg());
        map.put("errorRate", server.getErrorRate());
        map.put("isHealthy", server.isHealthy());
        map.put("isAvailable", server.isAvailable());
        return map;
    }
    
    /**
     * Perform health check on server
     */
    public Mono<Boolean> performHealthCheck(BackendServer server) {
        logger.debug("Performing health check on server: {}", server.getServerId());
        
        String healthCheckUrl = server.getHealthCheckUrl();
        if (healthCheckUrl == null) {
            healthCheckUrl = server.getUrl() + "/actuator/health";
        }
        
        return webClientBuilder.build()
                .get()
                .uri(healthCheckUrl)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(server.getHealthCheckTimeout()))
                .map(response -> {
                    server.markHealthy();
                    return true;
                })
                .onErrorResume(error -> {
                    logger.warn("Health check failed for server: {} - {}", server.getServerId(), error.getMessage());
                    server.markUnhealthy();
                    return Mono.just(false);
                });
    }
    
    /**
     * Get all server pools
     */
    public Map<String, List<BackendServer>> getAllServerPools() {
        return new HashMap<>(serverPools);
    }
}
