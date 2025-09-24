package com.iot.platform.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global Authentication Filter for API Gateway
 * 
 * This filter validates JWT tokens for protected endpoints
 * and adds user context to downstream services.
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";

    // Public endpoints that don't require authentication
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
        "/api/auth/login",
        "/api/auth/register",
        "/api/auth/refresh",
        "/actuator/health",
        "/actuator/info"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Skip authentication for public endpoints
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        // Extract Authorization header
        String authHeader = request.getHeaders().getFirst(AUTHORIZATION_HEADER);
        
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            return handleUnauthorized(exchange);
        }

        // Extract JWT token
        String token = authHeader.substring(BEARER_PREFIX.length());
        
        // Validate token (in production, use proper JWT validation)
        if (isValidToken(token)) {
            // Add user context to request headers
            ServerHttpRequest modifiedRequest = request.mutate()
                .header(USER_ID_HEADER, extractUserId(token))
                .header(USER_ROLE_HEADER, extractUserRole(token))
                .build();

            ServerWebExchange modifiedExchange = exchange.mutate()
                .request(modifiedRequest)
                .build();

            return chain.filter(modifiedExchange);
        } else {
            return handleUnauthorized(exchange);
        }
    }

    @Override
    public int getOrder() {
        return -100; // High priority
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream()
            .anyMatch(path::startsWith);
    }

    private boolean isValidToken(String token) {
        // In production, implement proper JWT validation
        // For demo purposes, accept any non-empty token
        return token != null && !token.trim().isEmpty() && token.length() > 10;
    }

    private String extractUserId(String token) {
        // In production, extract from JWT claims
        // For demo purposes, return a mock user ID
        return "user-123";
    }

    private String extractUserRole(String token) {
        // In production, extract from JWT claims
        // For demo purposes, return a mock role
        return "USER";
    }

    private Mono<Void> handleUnauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        
        String body = "{\"error\":\"Unauthorized\",\"message\":\"Invalid or missing authentication token\"}";
        
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }
}
