package com.ecommerce.api.controller;

import com.ecommerce.api.dto.MessageResponse;
import com.ecommerce.api.dto.cart.*;
import com.ecommerce.api.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for shopping cart operations
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@RequestHeader("Authorization") String token) {
        // Extract user ID from token (simplified - in production parse JWT)
        Long userId = extractUserIdFromToken(token);
        CartResponse response = cartService.getCart(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
        @RequestHeader("Authorization") String token,
        @Valid @RequestBody AddToCartRequest request
    ) {
        Long userId = extractUserIdFromToken(token);
        CartResponse response = cartService.addItem(userId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
        @RequestHeader("Authorization") String token,
        @PathVariable Long itemId,
        @RequestBody UpdateCartItemRequest request
    ) {
        Long userId = extractUserIdFromToken(token);
        CartResponse response = cartService.updateItem(userId, itemId, request.quantity());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
        @RequestHeader("Authorization") String token,
        @PathVariable Long itemId
    ) {
        Long userId = extractUserIdFromToken(token);
        CartResponse response = cartService.removeItem(userId, itemId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<MessageResponse> clearCart(@RequestHeader("Authorization") String token) {
        Long userId = extractUserIdFromToken(token);
        cartService.clearCart(userId);
        return ResponseEntity.ok(new MessageResponse("Cart cleared successfully"));
    }

    // Helper method to extract user ID from token (simplified)
    private Long extractUserIdFromToken(String token) {
        // In production, parse JWT token and extract user ID
        // For demo, extract from token string
        if (token != null && token.startsWith("Bearer access_token_")) {
            String[] parts = token.split("_");
            if (parts.length >= 3) {
                return Long.parseLong(parts[2]);
            }
        }
        return 1L; // Default user for demo
    }

    // Update cart item request DTO
    public record UpdateCartItemRequest(Integer quantity) {}
}
