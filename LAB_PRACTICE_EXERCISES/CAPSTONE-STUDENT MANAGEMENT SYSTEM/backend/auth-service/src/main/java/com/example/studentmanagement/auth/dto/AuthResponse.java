package com.example.studentmanagement.auth.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        String role,
        Long studentId) {}
