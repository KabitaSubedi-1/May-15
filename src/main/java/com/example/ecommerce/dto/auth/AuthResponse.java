package com.example.ecommerce.dto.auth;

import com.example.ecommerce.entity.enums.Role;

public class AuthResponse {

    private final String token;
    private final String tokenType;
    private final Long userId;
    private final String fullName;
    private final String email;
    private final Role role;

    public AuthResponse(String token, String tokenType, Long userId, String fullName, String email, Role role) {
        this.token = token;
        this.tokenType = tokenType;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}
