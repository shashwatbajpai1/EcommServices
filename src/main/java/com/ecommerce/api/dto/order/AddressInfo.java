package com.ecommerce.api.dto.order;

/**
 * Address information DTO
 */
public record AddressInfo(
    String street,
    String city,
    String state,
    String zipCode,
    String country
) {}
