package com.catalog.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserSummary user
) {
    public record UserSummary(
            int id,
            String username,
            String email,
            String role
    ) {
    }
}

