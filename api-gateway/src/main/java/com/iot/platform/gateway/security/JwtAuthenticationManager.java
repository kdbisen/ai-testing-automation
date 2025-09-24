package com.iot.platform.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT Authentication Manager
 * 
 * Implements JWT-based authentication for microservices:
 * - Token validation and parsing
 * - User context extraction
 * - Role-based access control
 * - Token expiration handling
 * - Security event logging
 * 
 * Security Features:
 * - HMAC-SHA256 signature validation
 * - Token expiration validation
 * - Role extraction and mapping
 * - User context propagation
 * - Security audit logging
 * 
 * @author IoT Platform Team
 * @version 1.0.0
 */
@Component
public class JwtAuthenticationManager implements ReactiveAuthenticationManager {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationManager.class);

    @Value("${jwt.secret:mySecretKey}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400}") // 24 hours
    private long jwtExpiration;

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String token = authentication.getCredentials().toString();
        
        try {
            // Parse and validate JWT token
            Claims claims = parseToken(token);
            
            // Extract user information
            String userId = claims.getSubject();
            String username = claims.get("username", String.class);
            String email = claims.get("email", String.class);
            List<String> roles = extractRoles(claims);
            
            // Validate token expiration
            if (isTokenExpired(claims)) {
                logger.warn("Token expired for user: {}", userId);
                return Mono.error(new SecurityException("Token expired"));
            }
            
            // Create authorities from roles
            List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
            
            // Create authentication object
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                userId, null, authorities
            );
            
            // Add additional user context
            auth.setDetails(createUserContext(userId, username, email, roles));
            
            logger.debug("User authenticated successfully: {} with roles: {}", userId, roles);
            
            return Mono.just(auth);
            
        } catch (Exception e) {
            logger.error("Authentication failed for token: {}", token.substring(0, Math.min(20, token.length())), e);
            return Mono.error(new SecurityException("Invalid token"));
        }
    }

    /**
     * Parse JWT token and extract claims
     */
    private Claims parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    /**
     * Extract roles from JWT claims
     */
    private List<String> extractRoles(Claims claims) {
        Object rolesObj = claims.get("roles");
        
        if (rolesObj instanceof List) {
            return (List<String>) rolesObj;
        } else if (rolesObj instanceof String) {
            return Arrays.asList(((String) rolesObj).split(","));
        } else {
            return Arrays.asList("USER"); // Default role
        }
    }

    /**
     * Check if token is expired
     */
    private boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new java.util.Date());
    }

    /**
     * Create user context for downstream services
     */
    private UserContext createUserContext(String userId, String username, String email, List<String> roles) {
        UserContext context = new UserContext();
        context.setUserId(userId);
        context.setUsername(username);
        context.setEmail(email);
        context.setRoles(roles);
        context.setAuthenticatedAt(System.currentTimeMillis());
        return context;
    }

    /**
     * User Context for downstream services
     */
    public static class UserContext {
        private String userId;
        private String username;
        private String email;
        private List<String> roles;
        private long authenticatedAt;

        // Getters and Setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }

        public long getAuthenticatedAt() { return authenticatedAt; }
        public void setAuthenticatedAt(long authenticatedAt) { this.authenticatedAt = authenticatedAt; }

        public boolean hasRole(String role) {
            return roles != null && roles.contains(role.toUpperCase());
        }

        public boolean isAdmin() {
            return hasRole("ADMIN");
        }

        public boolean isUser() {
            return hasRole("USER");
        }

        @Override
        public String toString() {
            return String.format("UserContext{userId='%s', username='%s', email='%s', roles=%s}", 
                userId, username, email, roles);
        }
    }
}
