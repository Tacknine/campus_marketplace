package com.campus.marketplace.auth.event;

import java.util.List;

public class UserRegisteredEvent {
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private List<String> roles;

    public UserRegisteredEvent() {
    }

    public UserRegisteredEvent(Long userId, String username, String email, String fullName, List<String> roles) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.roles = roles;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
