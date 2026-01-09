package com.ecommerce.api.service;

import com.ecommerce.api.dto.order.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for order operations
 * Now with JSON file persistence
 */
@Service
public class OrderService {

    private final Map<Long, OrderData> orders = new ConcurrentHashMap<>();
    private final AtomicLong orderIdCounter = new AtomicLong(1);
    private final ObjectMapper objectMapper;
    private final File ordersFile;

    public OrderService() {
        // Initialize Jackson ObjectMapper with Java 8 date/time support
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // Define the JSON file location in the workspace
        this.ordersFile = new File("orders-data.json");
        
        // Load existing orders from file on startup
        loadOrdersFromFile();
    }

    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        Long orderId = orderIdCounter.getAndIncrement();
        String orderNumber = String.format("ORD-2026-%06d", orderId);

        // Sample order items (in real app, get from cart)
        List<OrderItemResponse> items = List.of(
            new OrderItemResponse(1L, "MacBook Pro 14", "MBP-14-M3-16-512", 1, 1999.99, 1799.99, 1799.99),
            new OrderItemResponse(2L, "AirPods Pro", "AIRPODS-PRO-2", 2, 249.99, 249.99, 499.98)
        );

        // Sample addresses
        AddressInfo shippingAddress = new AddressInfo(
            "123 Main St",
            "Springfield",
            "IL",
            "62701",
            "USA"
        );

        AddressInfo billingAddress = new AddressInfo(
            "123 Main St",
            "Springfield",
            "IL",
            "62701",
            "USA"
        );

        // Calculate pricing
        double subtotal = items.stream().mapToDouble(OrderItemResponse::subtotal).sum();
        double tax = subtotal * 0.09;
        double shipping = 0.0;
        double discount = request.couponCode() != null ? subtotal * 0.2 : 0.0; // 20% discount
        double total = subtotal + tax + shipping - discount;

        OrderPricing pricing = new OrderPricing(subtotal, tax, shipping, discount, total);

        OrderResponse response = new OrderResponse(
            orderId,
            orderNumber,
            userId,
            "PENDING",
            items,
            shippingAddress,
            billingAddress,
            pricing,
            request.paymentMethod(),
            "PENDING",
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(3)
        );

        // Store order
        orders.put(orderId, new OrderData(orderId, userId, response));
        
        // Persist to file
        saveOrdersToFile();

        return response;
    }

    public OrderResponse getOrder(Long userId, Long orderId) {
        OrderData orderData = orders.get(orderId);
        if (orderData == null || !orderData.userId().equals(userId)) {
            throw new IllegalArgumentException("Order not found");
        }
        return orderData.order();
    }

    public List<OrderResponse> getUserOrders(Long userId) {
        return orders.values().stream()
            .filter(order -> order.userId().equals(userId))
            .map(OrderData::order)
            .toList();
    }

    /**
     * Get order status by order ID and user ID
     */
    public OrderStatusResponse getOrderStatus(Long userId, Long orderId) {
        OrderData orderData = orders.get(orderId);
        if (orderData == null || !orderData.userId().equals(userId)) {
            throw new IllegalArgumentException("Order not found");
        }
        
        OrderResponse order = orderData.order();
        
        // Generate tracking info based on status
        String trackingInfo = generateTrackingInfo(order.status(), order.createdAt());
        
        return new OrderStatusResponse(
            order.orderId(),
            order.orderNumber(),
            order.status(),
            order.paymentStatus(),
            order.createdAt(),
            order.estimatedDelivery(),
            trackingInfo
        );
    }

    /**
     * Generate tracking information based on order status
     */
    private String generateTrackingInfo(String status, LocalDateTime createdAt) {
        return switch (status) {
            case "PENDING" -> "Order received and is being processed";
            case "CONFIRMED" -> "Order confirmed and payment verified";
            case "PROCESSING" -> "Order is being prepared for shipment";
            case "SHIPPED" -> "Order has been shipped and is in transit";
            case "DELIVERED" -> "Order has been delivered successfully";
            case "CANCELLED" -> "Order has been cancelled";
            default -> "Order status: " + status;
        };
    }

    /**
     * Load orders from JSON file on startup
     */
    private void loadOrdersFromFile() {
        if (!ordersFile.exists()) {
            System.out.println("No existing orders file found. Starting with empty orders.");
            return;
        }

        try {
            List<OrderData> orderList = objectMapper.readValue(
                ordersFile, 
                new TypeReference<List<OrderData>>() {}
            );

            // Restore orders to the map
            for (OrderData orderData : orderList) {
                orders.put(orderData.id(), orderData);
                
                // Update counter to be higher than the highest existing ID
                if (orderData.id() >= orderIdCounter.get()) {
                    orderIdCounter.set(orderData.id() + 1);
                }
            }

            System.out.println("Loaded " + orderList.size() + " orders from file.");
        } catch (IOException e) {
            System.err.println("Error loading orders from file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Save all orders to JSON file
     */
    private void saveOrdersToFile() {
        try {
            List<OrderData> orderList = new ArrayList<>(orders.values());
            objectMapper.writeValue(ordersFile, orderList);
            System.out.println("Saved " + orderList.size() + " orders to file: " + ordersFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error saving orders to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private record OrderData(
        Long id,
        Long userId,
        OrderResponse order
    ) {}
}
