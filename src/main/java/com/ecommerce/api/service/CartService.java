package com.ecommerce.api.service;

import com.ecommerce.api.dto.cart.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for shopping cart operations
 */
@Service
public class CartService {

    private final Map<Long, CartData> carts = new ConcurrentHashMap<>();
    private final AtomicLong cartIdCounter = new AtomicLong(1);
    private final AtomicLong itemIdCounter = new AtomicLong(1);

    public CartResponse getCart(Long userId) {
        CartData cart = carts.computeIfAbsent(userId, this::createEmptyCart);
        return toResponse(cart);
    }

    public CartResponse addItem(Long userId, AddToCartRequest request) {
        CartData cart = carts.computeIfAbsent(userId, this::createEmptyCart);
        
        // Check if item already exists
        Optional<CartItemData> existingItem = cart.items().stream()
            .filter(item -> item.productId().equals(request.productId()))
            .findFirst();

        List<CartItemData> updatedItems = new ArrayList<>(cart.items());
        
        if (existingItem.isPresent()) {
            // Update quantity
            updatedItems.remove(existingItem.get());
            updatedItems.add(new CartItemData(
                existingItem.get().id(),
                request.productId(),
                "Product " + request.productId(), // In real app, fetch from ProductService
                "https://cdn.example.com/product-" + request.productId() + ".jpg",
                "SKU-" + request.productId(),
                existingItem.get().quantity() + request.quantity(),
                199.99,
                179.99,
                179.99 * (existingItem.get().quantity() + request.quantity())
            ));
        } else {
            // Add new item
            CartItemData newItem = new CartItemData(
                itemIdCounter.getAndIncrement(),
                request.productId(),
                "Product " + request.productId(),
                "https://cdn.example.com/product-" + request.productId() + ".jpg",
                "SKU-" + request.productId(),
                request.quantity(),
                199.99,
                179.99,
                179.99 * request.quantity()
            );
            updatedItems.add(newItem);
        }

        CartData updatedCart = new CartData(
            cart.id(),
            userId,
            updatedItems,
            LocalDateTime.now()
        );
        carts.put(userId, updatedCart);
        
        return toResponse(updatedCart);
    }

    public CartResponse updateItem(Long userId, Long itemId, Integer quantity) {
        CartData cart = carts.get(userId);
        if (cart == null) {
            throw new IllegalArgumentException("Cart not found");
        }

        List<CartItemData> updatedItems = cart.items().stream()
            .map(item -> item.id().equals(itemId) ? 
                new CartItemData(
                    item.id(),
                    item.productId(),
                    item.productName(),
                    item.productImage(),
                    item.sku(),
                    quantity,
                    item.unitPrice(),
                    item.salePrice(),
                    item.salePrice() * quantity
                ) : item)
            .toList();

        CartData updatedCart = new CartData(cart.id(), userId, updatedItems, LocalDateTime.now());
        carts.put(userId, updatedCart);
        
        return toResponse(updatedCart);
    }

    public CartResponse removeItem(Long userId, Long itemId) {
        CartData cart = carts.get(userId);
        if (cart == null) {
            throw new IllegalArgumentException("Cart not found");
        }

        List<CartItemData> updatedItems = cart.items().stream()
            .filter(item -> !item.id().equals(itemId))
            .toList();

        CartData updatedCart = new CartData(cart.id(), userId, updatedItems, LocalDateTime.now());
        carts.put(userId, updatedCart);
        
        return toResponse(updatedCart);
    }

    public void clearCart(Long userId) {
        carts.put(userId, createEmptyCart(userId));
    }

    private CartData createEmptyCart(Long userId) {
        return new CartData(cartIdCounter.getAndIncrement(), userId, new ArrayList<>(), LocalDateTime.now());
    }

    private CartResponse toResponse(CartData cart) {
        List<CartItemResponse> items = cart.items().stream()
            .map(item -> new CartItemResponse(
                item.id(),
                item.productId(),
                item.productName(),
                item.productImage(),
                item.sku(),
                item.quantity(),
                item.unitPrice(),
                item.salePrice(),
                item.subtotal()
            ))
            .toList();

        double subtotal = items.stream().mapToDouble(CartItemResponse::subtotal).sum();
        double tax = subtotal * 0.09; // 9% tax
        double shipping = subtotal > 100 ? 0.0 : 15.0;
        double discount = 0.0;
        double total = subtotal + tax + shipping - discount;
        int itemCount = items.stream().mapToInt(CartItemResponse::quantity).sum();

        return new CartResponse(
            cart.id(),
            cart.userId(),
            items,
            subtotal,
            tax,
            shipping,
            discount,
            total,
            itemCount,
            cart.updatedAt()
        );
    }

    private record CartData(
        Long id,
        Long userId,
        List<CartItemData> items,
        LocalDateTime updatedAt
    ) {}

    private record CartItemData(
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
}
