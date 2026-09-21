package com.campus.marketplace.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilterFactory extends AbstractGatewayFilterFactory<JwtGatewayFilterFactory.Config> {

    @Value("${JWT_SECRET:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String secretKey;

    public JwtGatewayFilterFactory() {
        super(Config.class);
    }

    public static class Config {
        // No configuration needed
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            String method = request.getMethod().name();

            System.out.println("=== JwtGatewayFilter EXECUTING for path: " + path + " (Method: " + method + ") ===");

            // ============================================================
            // 1. PUBLIC PATHS - No authentication required
            // ============================================================
            if (isPublicPath(path, method)) {
                System.out.println("=== Public path, skipping JWT validation ===");
                return chain.filter(exchange);
            }

            // ============================================================
            // 2. CHECK AUTHORIZATION HEADER
            // ============================================================
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                System.out.println("=== ❌ No Authorization Header - UNAUTHORIZED ===");
                return onError(exchange, "Authentication required. Please login first.", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);
            System.out.println("=== Token received (length: " + token.length() + ") ===");

            // ============================================================
            // 3. VALIDATE TOKEN AND EXTRACT USER INFO
            // ============================================================
            try {
                Claims claims = getClaims(token);

                Long userId = claims.get("userId", Long.class);
                String username = claims.getSubject();
                String email = claims.get("email", String.class);

                @SuppressWarnings("unchecked")
                List<String> roles = (List<String>) claims.get("roles");
                String roleStr = roles != null && !roles.isEmpty() ? roles.get(0) : "ROLE_BUYER";

                System.out.println("=== ✅ User authenticated: ID=" + userId + ", Role=" + roleStr + " ===");

                // ============================================================
                // 4. ADD USER HEADERS FOR DOWNSTREAM SERVICES
                // ============================================================
                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-User-Id", String.valueOf(userId))
                        .header("X-User-Username", username != null ? username : "")
                        .header("X-User-Email", email != null ? email : "")
                        .header("X-User-Role", roleStr)
                        .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());

            } catch (Exception e) {
                System.out.println("=== ❌ JWT validation failed: " + e.getMessage() + " ===");
                return onError(exchange, "Invalid token: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private boolean isPublicPath(String path, String method) {
        // Auth endpoints - public
        if (path.contains("/auth/login") || path.contains("/auth/register") ||
            path.contains("/auth/refresh") || path.contains("/auth/forgot-password") ||
            path.contains("/auth/reset-password") ||
            path.contains("/api/auth/login") || path.contains("/api/auth/register") ||
            path.contains("/api/auth/refresh") || path.contains("/api/auth/forgot-password") ||
            path.contains("/api/auth/reset-password")) {
            return true;
        }

        // Products - GET only public
        if (path.contains("/api/products") && "GET".equals(method)) {
            return true;
        }

        // Orders - GET only public
        if (path.contains("/api/orders") && "GET".equals(method)) {
            return true;
        }

        // Tracking - GET only public
        if (path.contains("/api/tracking") && "GET".equals(method)) {
            return true;
        }

        if (path.contains("/api/categories") && "GET".equals(method)) {
            return true;
        }
        if (path.contains("/categories") && "GET".equals(method)) {
            return true;
        }

        // Payments - ALL require authentication
        if (path.contains("/api/payments")) {
            return false;
        }

        // Default - secure
        return false;
    }

    private Claims getClaims(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }
}