package com.campus.marketplace.auth.service;

import com.campus.marketplace.auth.dto.request.LoginRequest;
import com.campus.marketplace.auth.dto.request.RegisterRequest;
import com.campus.marketplace.auth.dto.response.AuthResponse;
import com.campus.marketplace.auth.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(String refreshToken);
}
