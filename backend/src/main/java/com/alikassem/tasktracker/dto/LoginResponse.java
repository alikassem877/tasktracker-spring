package com.alikassem.tasktracker.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}