package com.ecommerce.api.dto.auth;

import java.util.List;

/**
 * Response DTO for authentication (register/login)
 */
public record AuthResponse(
    Long userId,
    String username,
    String email,
    String firstName,
    String lastName,
    String accessToken,
    String refreshToken,
    String tokenType,
    Integer expiresIn,
    List<String> roles
) {
    public AuthResponse(Long userId, String username, String email, 
                       String firstName, String lastName, 
                       String accessToken, String refreshToken) {
        this(userId, username, email, firstName, lastName, 
             accessToken, refreshToken, "Bearer", 3600, List.of("ROLE_USER"));
    }
}
