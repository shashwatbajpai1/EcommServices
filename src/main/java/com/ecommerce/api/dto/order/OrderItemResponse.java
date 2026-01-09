package com.ecommerce.api.dto.order;

/**
 * Response DTO for order item
 */
public record OrderItemResponse(
    Long productId,
    String productName,
    String sku,
    Integer quantity,
    Double unitPrice,
    Double salePrice,
    Double subtotal
) {}
