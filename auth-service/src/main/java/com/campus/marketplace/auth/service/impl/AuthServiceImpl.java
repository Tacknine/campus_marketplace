package com.campus.marketplace.auth.service.impl;

import com.campus.marketplace.auth.dto.request.LoginRequest;
import com.campus.marketplace.auth.dto.request.RegisterRequest;
import com.campus.marketplace.auth.dto.response.AuthResponse;
import com.campus.marketplace.auth.dto.response.UserResponse;
import com.campus.marketplace.auth.entity.RefreshToken;
import com.campus.marketplace.auth.entity.Role;
import com.campus.marketplace.auth.entity.User;
import com.campus.marketplace.auth.event.UserRegisteredEvent;
import com.campus.marketplace.auth.event.producer.UserEventProducer;
import com.campus.marketplace.auth.mapper.UserMapper;
import com.campus.marketplace.auth.repository.RefreshTokenRepository;
import com.campus.marketplace.auth.repository.RoleRepository;
import com.campus.marketplace.auth.repository.UserRepository;
import com.campus.marketplace.auth.security.JwtUtil;
import com.campus.marketplace.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final UserEventProducer userEventProducer;

    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshExpirationMs;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil,
                           UserDetailsService userDetailsService,
                           UserEventProducer userEventProducer) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.userEventProducer = userEventProducer;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());

        // Assign roles
        Set<Role> roles = new HashSet<>();
        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            // Default role: BUYER - create if not exists
            Role buyerRole = roleRepository.findByName("ROLE_BUYER")
                    .orElseGet(() -> {
                        Role newRole = new Role();
                        newRole.setName("ROLE_BUYER");
                        return roleRepository.save(newRole);
                    });
            roles.add(buyerRole);
        } else {
            for (String roleName : request.getRoles()) {
                String formattedRole = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName.toUpperCase();
                Role role = roleRepository.findByName(formattedRole)
                        .orElseGet(() -> {
                            Role newRole = new Role();
                            newRole.setName(formattedRole);
                            return roleRepository.save(newRole);
                        });
                roles.add(role);
            }
        }
        user.setRoles(roles);

        // Save user to database
        User savedUser = userRepository.save(user);

        // Fire User Registered Event for Kafka
        List<String> roleNames = roles.stream().map(Role::getName).collect(Collectors.toList());
        UserRegisteredEvent event = new UserRegisteredEvent(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                roleNames
        );

        // Send event (handles Kafka exception gracefully)
        try {
            userEventProducer.sendUserRegisteredEvent(event);
        } catch (Exception e) {
            // Log error but don't fail registration if Kafka is down
            System.err.println("Failed to send user registered event: " + e.getMessage());
        }

        return UserMapper.toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateToken(userDetails, user.getId(), user.getEmail(), roles);

        // ✅ FIX: Delete using native query if deleteByUser doesn't work
        refreshTokenRepository.deleteByUserId(user.getId());  // Tumia hii method

        String tokenStr = UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenStr);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, tokenStr, user.getId(), user.getUsername(), user.getEmail(), roles);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String refreshTokenStr) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database"));

        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please sign in again");
        }

        User user = token.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        String newAccessToken = jwtUtil.generateToken(userDetails, user.getId(), user.getEmail(), roles);

        // Rotate refresh token
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(refreshExpirationMs));
        RefreshToken rotatedToken = refreshTokenRepository.save(token);

        return new AuthResponse(newAccessToken, rotatedToken.getToken(), user.getId(), user.getUsername(), user.getEmail(), roles);
    }
}