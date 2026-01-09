package com.ecommerce.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * E-commerce API Application
 * Main entry point for the Spring Boot application
 */
@SpringBootApplication
public class EcommerceApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApiApplication.class, args);
        System.out.println("\n🚀 E-commerce API is running on http://localhost:8080");
        System.out.println("📚 API Documentation: http://localhost:8080/api");
        System.out.println("🔐 Authentication endpoints: /api/auth/*");
        System.out.println("📦 Product endpoints: /api/products/*");
        System.out.println("🛒 Cart endpoints: /api/cart/*");
        System.out.println("📋 Order endpoints: /api/orders/*\n");
    }
}
