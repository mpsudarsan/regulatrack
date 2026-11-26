package com.regulatrack.dto;

import com.regulatrack.enums.RoleName;

/**
 * Authentication response returning JWT access token and user role.
 */
public class AuthResponse {

    private String token;
    private String username;
    private String fullName;
    private RoleName role;

    public AuthResponse() {
    }

    public AuthResponse(String token, String username, String fullName, RoleName role) {
        this.token = token;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public RoleName getRole() {
        return role;
    }

    public void setRole(RoleName role) {
        this.role = role;
    }
}
