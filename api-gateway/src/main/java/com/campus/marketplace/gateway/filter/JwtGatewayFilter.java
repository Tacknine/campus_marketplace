package com.campus.marketplace.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

@Component
public class JwtGatewayFilter extends AbstractGatewayFilterFactory<JwtGatewayFilter.Config> {

    @Value("${jwt.secret:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String secretKey;

    public JwtGatewayFilter() {
        super(Config.class);
    }

    public static class Config {
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            System.out.println("=== JwtGatewayFilter EXECUTING for path: " + path + " ===");

            // Strip any incoming X-User-* headers to prevent spoofing
            ServerHttpRequest.Builder requestBuilder = request.mutate();
            requestBuilder.headers(httpHeaders -> {
                httpHeaders.remove("X-User-Id");
                httpHeaders.remove("X-User-Username");
                httpHeaders.remove("X-User-Email");
                httpHeaders.remove("X-User-Role");
            });

            // Public paths
            if (path.contains("/auth/login") || path.contains("/auth/register") || path.contains("/auth/refresh")) {
                System.out.println("=== Public path, skipping JWT validation ===");
                return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
            }

            // Check Authorization header
            if (!request.getHeaders().containsKey("Authorization")) {
                System.out.println("=== No Authorization Header, forwarding request without user context ===");
                return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
            }

            String authHeader = request.getHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                System.out.println("=== Invalid Authorization header format ===");
                return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
            }

            String token = authHeader.substring(7);
            try {
                Claims claims = getClaims(token);

                // ✅ EXTRACT USER ID FROM CLAIMS (as Long)
                Long userId = claims.get("userId", Long.class);
                String username = claims.getSubject();
                String email = claims.get("email", String.class);

                @SuppressWarnings("unchecked")
                List<String> roles = (List<String>) claims.get("roles");
                String roleStr = roles != null && !roles.isEmpty() ? roles.get(0) : "BUYER";

                System.out.println("=== Extracted from JWT ===");
                System.out.println("userId: " + userId);
                System.out.println("username: " + username);
                System.out.println("email: " + email);
                System.out.println("roles: " + roles);

                // ✅ ADD HEADERS WITH USER_ID (not username)
                requestBuilder.header("X-User-Id", String.valueOf(userId))
                        .header("X-User-Username", username != null ? username : "")
                        .header("X-User-Email", email != null ? email : "")
                        .header("X-User-Role", roleStr);

                System.out.println("=== Headers added - X-User-Id: " + userId + ", X-User-Role: " + roleStr + " ===");

                return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
            } catch (Exception e) {
                System.out.println("=== JWT validation failed: " + e.getMessage() + " ===");
                return onError(exchange, "JWT validation failed: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private Claims getClaims(String token) {
        Key key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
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