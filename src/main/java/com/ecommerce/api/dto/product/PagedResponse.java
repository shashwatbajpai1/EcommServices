package com.ecommerce.api.dto.product;

import java.util.List;

/**
 * Generic paged response DTO
 */
public record PagedResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages
) {}
