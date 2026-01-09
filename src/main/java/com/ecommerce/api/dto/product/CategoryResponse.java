package com.ecommerce.api.dto.product;

/**
 * Response DTO for product category
 */
public record CategoryResponse(
    Long id,
    String name,
    Integer productCount,
    String slug
) {}
