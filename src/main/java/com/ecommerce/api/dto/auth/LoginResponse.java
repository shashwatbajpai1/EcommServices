package com.ecommerce.api.dto.auth;

import java.util.List;

/**
 * Response DTO for login endpoint
 */
public record LoginResponse(
    String email,
    String accessToken,
    String refreshToken,
    Integer expiresIn,
    List<String> roles
) {}
