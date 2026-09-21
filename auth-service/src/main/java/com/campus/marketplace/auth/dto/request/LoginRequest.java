package com.campus.marketplace.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login Request")
public class LoginRequest {

    @Schema(description = "Username", example = "johnstudent", required = true)
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @Schema(description = "Password", example = "password123", required = true)
    @NotBlank(message = "Password cannot be blank")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}