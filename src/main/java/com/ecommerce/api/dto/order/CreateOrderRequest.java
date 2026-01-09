package com.ecommerce.api.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating an order
 */
public record CreateOrderRequest(
    @NotNull(message = "Shipping address ID is required")
    Long shippingAddressId,

    @NotNull(message = "Billing address ID is required")
    Long billingAddressId,

    @NotBlank(message = "Payment method is required")
    String paymentMethod,

    String couponCode,

    String notes
) {}
