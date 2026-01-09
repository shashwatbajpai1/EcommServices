package com.ecommerce.api.dto.auth;

/**
 * Response DTO for token refresh
 */
public record TokenResponse(
    String accessToken,
    String tokenType,
    Integer expiresIn
) {
    public TokenResponse(String accessToken) {
        this(accessToken, "Bearer", 3600);
    }
}
