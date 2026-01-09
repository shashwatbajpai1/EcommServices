package com.ecommerce.api.dto.order;

/**
 * Order pricing details DTO
 */
public record OrderPricing(
    Double subtotal,
    Double tax,
    Double shipping,
    Double discount,
    Double total
) {}
