package com.ecommerce.api.dto.order;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for order
 */
public record OrderResponse(
    Long orderId,
    String orderNumber,
    Long userId,
    String status,
    List<OrderItemResponse> items,
    AddressInfo shippingAddress,
    AddressInfo billingAddress,
    OrderPricing pricing,
    String paymentMethod,
    String paymentStatus,
    LocalDateTime createdAt,
    LocalDateTime estimatedDelivery
) {}
