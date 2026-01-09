package com.ecommerce.api.dto.cart;

/**
 * Response DTO for cart item
 */
public record CartItemResponse(
    Long id,
    Long productId,
    String productName,
    String productImage,
    String sku,
    Integer quantity,
    Double unitPrice,
    Double salePrice,
    Double subtotal
) {}
