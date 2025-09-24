package com.iot.platform.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authorization.AuthorizationWebFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * Advanced Security Configuration
 * 
 * Implements comprehensive security patterns for microservices architecture:
 * - Zero Trust Security Model
 * - Defense in Depth
 * - Principle of Least Privilege
 * - Security by Design
 * - OAuth2/JWT Integration
 * - Rate Limiting and DDoS Protection
 * - API Security Best Practices
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    /**
     * Security Web Filter Chain
     * 
     * Implements Zero Trust Security Model:
     * - Never trust, always verify
     * - Verify every request
     * - Use least privilege access
     * - Assume breach mentality
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            // Disable CSRF for stateless API
            .csrf().disable()
            
            // Configure CORS
            .cors().configurationSource(corsConfigurationSource())
            
            // Configure authentication
            .and()
            .authenticationManager(authenticationManager())
            
            // Configure authorization
            .authorizeExchange()
                // Public endpoints
                .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                .pathMatchers("/api/auth/login", "/api/auth/register", "/api/auth/refresh").permitAll()
                
                // Device endpoints require authentication
                .pathMatchers("/api/devices/**").authenticated()
                
                // Data endpoints require authentication and specific roles
                .pathMatchers("/api/data/**").hasAnyRole("USER", "ADMIN")
                
                // Admin endpoints require admin role
                .pathMatchers("/api/admin/**").hasRole("ADMIN")
                
                // All other requests require authentication
                .anyExchange().authenticated()
            
            // Configure exception handling
            .and()
            .exceptionHandling()
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            
            // Configure session management (stateless)
            .and()
            .sessionManagement().disable()
            
            // Add custom security filters
            .addFilterBefore(rateLimitingFilter(), AuthenticationWebFilter.class)
            .addFilterBefore(securityHeadersFilter(), AuthenticationWebFilter.class)
            .addFilterBefore(requestValidationFilter(), AuthenticationWebFilter.class)
            .addFilterAfter(auditLoggingFilter(), AuthorizationWebFilter.class)
            
            .build();
    }

    /**
     * CORS Configuration
     * 
     * Implements secure CORS policy:
     * - Specific origins only
     * - Limited methods and headers
     * - Credentials handling
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow specific origins (in production, use environment variables)
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",  // React frontend
            "https://iot-platform.com"  // Production frontend
        ));
        
        // Allow specific methods
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));
        
        // Allow specific headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization", "Content-Type", "X-Requested-With", 
            "X-User-Id", "X-User-Role", "X-Request-ID"
        ));
        
        // Expose headers to client
        configuration.setExposedHeaders(Arrays.asList(
            "X-Request-ID", "X-Response-Time", "X-Rate-Limit-Remaining"
        ));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Cache preflight response
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    /**
     * Authentication Manager
     * 
     * Implements JWT-based authentication:
     * - Token validation
     * - User context extraction
     * - Role-based access control
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        return new JwtAuthenticationManager();
    }

    /**
     * Authentication Entry Point
     * 
     * Handles unauthenticated requests:
     * - Returns proper HTTP status
     * - Provides error details
     * - Logs security events
     */
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new CustomAuthenticationEntryPoint();
    }

    /**
     * Access Denied Handler
     * 
     * Handles unauthorized requests:
     * - Returns proper HTTP status
     * - Provides error details
     * - Logs security events
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new CustomAccessDeniedHandler();
    }

    /**
     * Rate Limiting Filter
     * 
     * Implements DDoS protection:
     * - Request rate limiting
     * - IP-based throttling
     * - Burst protection
     * - Sliding window algorithm
     */
    @Bean
    public RateLimitingFilter rateLimitingFilter() {
        return new RateLimitingFilter();
    }

    /**
     * Security Headers Filter
     * 
     * Adds security headers:
     * - Content Security Policy
     * - X-Frame-Options
     * - X-Content-Type-Options
     * - Strict-Transport-Security
     * - X-XSS-Protection
     */
    @Bean
    public SecurityHeadersFilter securityHeadersFilter() {
        return new SecurityHeadersFilter();
    }

    /**
     * Request Validation Filter
     * 
     * Validates incoming requests:
     * - Input sanitization
     * - SQL injection prevention
     * - XSS prevention
     * - Request size limits
     */
    @Bean
    public RequestValidationFilter requestValidationFilter() {
        return new RequestValidationFilter();
    }

    /**
     * Audit Logging Filter
     * 
     * Logs security events:
     * - Authentication attempts
     * - Authorization decisions
     * - Security violations
     * - Request/response logging
     */
    @Bean
    public AuditLoggingFilter auditLoggingFilter() {
        return new AuditLoggingFilter();
    }
}
