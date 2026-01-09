package com.ecommerce.api.dto.cart;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for shopping cart
 */
public record CartResponse(
    Long id,
    Long userId,
    List<CartItemResponse> items,
    Double subtotal,
    Double tax,
    Double shipping,
    Double discount,
    Double total,
    Integer itemCount,
    LocalDateTime updatedAt
) {}
