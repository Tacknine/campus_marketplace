package com.campus.marketplace.auth.security;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    // ============================================================
    // PUBLIC ENDPOINTS - No JWT validation required
    // ============================================================
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
        "/api/auth/login",
        "/api/auth/register",
        "/api/auth/refresh",
        "/api/auth/forgot-password",
        "/api/auth/reset-password",
        "/actuator/health",
        "/v3/api-docs",
        "/swagger-ui.html"
    );

    private static final List<String> PUBLIC_PATH_PREFIXES = Arrays.asList(
        "/v3/api-docs/",
        "/swagger-ui/",
        "/swagger-resources/",
        "/webjars/"
    );

    public JwtFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String path = request.getServletPath();

        // ============================================================
        // SKIP JWT VALIDATION FOR PUBLIC ENDPOINTS
        // ============================================================
        if (isPublicEndpoint(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);

                // Debug logging
                System.out.println("=== Extracted from JWT ===");
                System.out.println("username: " + username);
                System.out.println("userId: " + jwtUtil.extractUserId(jwt));
                System.out.println("email: " + jwtUtil.extractEmail(jwt));
                System.out.println("roles: " + jwtUtil.extractRoles(jwt));

            } catch (Exception e) {
                logger.warn("JWT extraction failed: " + e.getMessage());
                System.out.println("JWT extraction failed: " + e.getMessage());
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);

                System.out.println("=== Authentication successful for user: " + username + " ===");
            } else {
                System.out.println("=== Token validation failed for user: " + username + " ===");
            }
        }

        filterChain.doFilter(request, response);
    }

    // ============================================================
    // CHECK IF ENDPOINT IS PUBLIC
    // ============================================================
    private boolean isPublicEndpoint(String path) {
        // Check exact matches
        for (String endpoint : PUBLIC_ENDPOINTS) {
            if (path.equals(endpoint)) {
                return true;
            }
        }

        // Check path prefixes
        for (String prefix : PUBLIC_PATH_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }

        return false;
    }
}