package com.suvika.auth_service;

public final class AuthDtos {
    public record RegisterRequest(String fullName, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(boolean success, String message, String token,
                               String email, String fullName, String role) {}
    private AuthDtos() {}
}
