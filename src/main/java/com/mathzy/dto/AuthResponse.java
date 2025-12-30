package com.mathzy.dto;

public class AuthResponse {
    public Long id;
    public String username;
    public String role;
    public String token;

    public AuthResponse(Long id, String username, String role, String token) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.token = token;
    }
}
