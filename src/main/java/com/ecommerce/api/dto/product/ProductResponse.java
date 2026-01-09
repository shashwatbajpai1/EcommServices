package com.ecommerce.api.dto.product;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for product information
 */
public record ProductResponse(
    Long id,
    String name,
    String description,
    String sku,
    Double price,
    Double salePrice,
    Double discount,
    String category,
    String brand,
    Integer stock,
    Double rating,
    Integer reviewCount,
    List<String> images,
    Map<String, String> specifications,
    List<String> tags,
    String availability,
    LocalDateTime createdAt
) {}
