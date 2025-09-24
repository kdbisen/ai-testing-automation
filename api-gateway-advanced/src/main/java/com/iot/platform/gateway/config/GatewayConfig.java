package com.iot.platform.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

/**
 * Gateway Configuration
 * 
 * Configures routes, filters, and policies for the API Gateway
 */
@Configuration
public class GatewayConfig {

    /**
     * Configure API Gateway routes
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Device Management Service Routes
                .route("device-management", r -> r
                        .path("/api/devices/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("device-management-cb")
                                        .setFallbackUri("forward:/fallback/device-management"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addResponseHeader("X-Response-Time", "${T(java.lang.System).currentTimeMillis()}")
                        )
                        .uri("lb://device-management-service")
                )
                
                // Data Processing Service Routes
                .route("data-processing", r -> r
                        .path("/api/data/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("data-processing-cb")
                                        .setFallbackUri("forward:/fallback/data-processing"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addResponseHeader("X-Response-Time", "${T(java.lang.System).currentTimeMillis()}")
                        )
                        .uri("lb://data-processing-service")
                )
                
                // AI Integration Service Routes
                .route("ai-integration", r -> r
                        .path("/api/ai/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("ai-integration-cb")
                                        .setFallbackUri("forward:/fallback/ai-integration"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addResponseHeader("X-Response-Time", "${T(java.lang.System).currentTimeMillis()}")
                        )
                        .uri("lb://ai-integration-service")
                )
                
                // Load Balancer Service Routes
                .route("load-balancer", r -> r
                        .path("/api/loadbalancer/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("load-balancer-cb")
                                        .setFallbackUri("forward:/fallback/load-balancer"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addResponseHeader("X-Response-Time", "${T(java.lang.System).currentTimeMillis()}")
                        )
                        .uri("lb://load-balancer-service")
                )
                
                // WebSocket Routes
                .route("websocket-device", r -> r
                        .path("/ws/devices/**")
                        .filters(f -> f
                                .stripPrefix(1)
                        )
                        .uri("lb:ws://device-management-service")
                )
                
                .route("websocket-data", r -> r
                        .path("/ws/data/**")
                        .filters(f -> f
                                .stripPrefix(1)
                        )
                        .uri("lb:ws://data-processing-service")
                )
                
                // Health Check Routes
                .route("health-check", r -> r
                        .path("/health/**")
                        .filters(f -> f
                                .stripPrefix(1)
                        )
                        .uri("lb://service-registry")
                )
                
                // Admin Routes (with authentication)
                .route("admin-routes", r -> r
                        .path("/admin/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("admin-cb")
                                        .setFallbackUri("forward:/fallback/admin"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(adminRateLimiter())
                                        .setKeyResolver(adminKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addRequestHeader("X-Admin", "true")
                        )
                        .uri("lb://config-server")
                )
                
                // Public API Routes
                .route("public-api", r -> r
                        .path("/public/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("public-api-cb")
                                        .setFallbackUri("forward:/fallback/public"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(publicRateLimiter())
                                        .setKeyResolver(ipKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                                .addRequestHeader("X-Public", "true")
                        )
                        .uri("lb://device-management-service")
                )
                
                // Default Route
                .route("default", r -> r
                        .path("/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName("default-cb")
                                        .setFallbackUri("forward:/fallback/default"))
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .addRequestHeader("X-Gateway", "api-gateway")
                        )
                        .uri("lb://device-management-service")
                )
                
                .build();
    }

    /**
     * Redis Rate Limiter for general API requests
     */
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(100, 200, 1); // 100 requests per second, 200 burst capacity
    }

    /**
     * Admin Rate Limiter for admin operations
     */
    @Bean
    public RedisRateLimiter adminRateLimiter() {
        return new RedisRateLimiter(50, 100, 1); // 50 requests per second, 100 burst capacity
    }

    /**
     * Public Rate Limiter for public API
     */
    @Bean
    public RedisRateLimiter publicRateLimiter() {
        return new RedisRateLimiter(200, 400, 1); // 200 requests per second, 400 burst capacity
    }

    /**
     * User Key Resolver for rate limiting
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Try to get user ID from JWT token
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                // Extract user ID from JWT token (simplified)
                return Mono.just("user:" + authHeader.substring(7, 17)); // First 10 chars of token
            }
            
            // Fallback to IP address
            String clientIp = exchange.getRequest().getRemoteAddress() != null ?
                    exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";
            return Mono.just("ip:" + clientIp);
        };
    }

    /**
     * Admin Key Resolver for admin operations
     */
    @Bean
    public KeyResolver adminKeyResolver() {
        return exchange -> {
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return Mono.just("admin:" + authHeader.substring(7, 17));
            }
            return Mono.just("admin:anonymous");
        };
    }

    /**
     * IP Key Resolver for public API
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String clientIp = exchange.getRequest().getRemoteAddress() != null ?
                    exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";
            return Mono.just("public:" + clientIp);
        };
    }
}
