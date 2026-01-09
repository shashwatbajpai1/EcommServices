package com.ecommerce.api.dto.order;

import java.time.LocalDateTime;

/**
 * Response DTO for order status tracking
 */
public record OrderStatusResponse(
    Long orderId,
    String orderNumber,
    String status,
    String paymentStatus,
    LocalDateTime createdAt,
    LocalDateTime estimatedDelivery,
    String trackingInfo
) {}
