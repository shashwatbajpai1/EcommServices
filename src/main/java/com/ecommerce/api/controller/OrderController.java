package com.ecommerce.api.controller;

import com.ecommerce.api.dto.order.*;
import com.ecommerce.api.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for order operations
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
        @RequestHeader("Authorization") String token,
        @Valid @RequestBody CreateOrderRequest request
    ) {
        Long userId = extractUserIdFromToken(token);
        OrderResponse response = orderService.createOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
        @RequestHeader("Authorization") String token,
        @PathVariable Long id
    ) {
        Long userId = extractUserIdFromToken(token);
        OrderResponse response = orderService.getOrder(userId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(
        @RequestHeader("Authorization") String token,
        @RequestParam(required = false) String status
    ) {
        Long userId = extractUserIdFromToken(token);
        List<OrderResponse> response = orderService.getUserOrders(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<OrderStatusResponse> getOrderStatus(
        @RequestHeader("Authorization") String token,
        @PathVariable Long id
    ) {
        Long userId = extractUserIdFromToken(token);
        OrderStatusResponse response = orderService.getOrderStatus(userId, id);
        return ResponseEntity.ok(response);
    }

    // Helper method to extract user ID from token
    private Long extractUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer access_token_")) {
            String[] parts = token.split("_");
            if (parts.length >= 3) {
                return Long.parseLong(parts[2]);
            }
        }
        return 1L;
    }
}
