package com.ecommerce.api.service;

import com.ecommerce.api.dto.product.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for product operations
 * In-memory implementation with sample data
 */
@Service
public class ProductService {

    private final Map<Long, ProductData> products = new ConcurrentHashMap<>();

    public ProductService() {
        // Initialize with sample products
        initializeSampleProducts();
    }

    public PagedResponse<ProductResponse> getProducts(
        String category,
        String brand,
        Double minPrice,
        Double maxPrice,
        String search,
        int page,
        int size
    ) {
        List<ProductResponse> allProducts = products.values().stream()
            .filter(p -> category == null || p.category().equals(category))
            .filter(p -> brand == null || p.brand().equals(brand))
            .filter(p -> minPrice == null || p.price() >= minPrice)
            .filter(p -> maxPrice == null || p.price() <= maxPrice)
            .filter(p -> search == null || 
                    p.name().toLowerCase().contains(search.toLowerCase()) ||
                    p.description().toLowerCase().contains(search.toLowerCase()))
            .map(this::toResponse)
            .collect(Collectors.toList());

        int start = page * size;
        int end = Math.min(start + size, allProducts.size());
        List<ProductResponse> pageContent = start < allProducts.size() ? 
            allProducts.subList(start, end) : List.of();

        return new PagedResponse<>(
            pageContent,
            page,
            size,
            allProducts.size(),
            (int) Math.ceil((double) allProducts.size() / size)
        );
    }

    public ProductResponse getProduct(Long id) {
        ProductData product = products.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        return toResponse(product);
    }

    public List<CategoryResponse> getCategories() {
        Map<String, Long> categoryCounts = products.values().stream()
            .collect(Collectors.groupingBy(ProductData::category, Collectors.counting()));

        return categoryCounts.entrySet().stream()
            .map(entry -> new CategoryResponse(
                (long) entry.getKey().hashCode(),
                entry.getKey(),
                entry.getValue().intValue(),
                entry.getKey().toLowerCase().replace(" ", "-")
            ))
            .collect(Collectors.toList());
    }

    public List<ProductResponse> getFeaturedProducts() {
        return products.values().stream()
            .filter(p -> p.tags().contains("featured"))
            .limit(10)
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    public List<ProductResponse> getDeals() {
        return products.values().stream()
            .filter(p -> p.discount() > 0)
            .limit(10)
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    private ProductResponse toResponse(ProductData data) {
        return new ProductResponse(
            data.id(),
            data.name(),
            data.description(),
            data.sku(),
            data.price(),
            data.salePrice(),
            data.discount(),
            data.category(),
            data.brand(),
            data.stock(),
            data.rating(),
            data.reviewCount(),
            data.images(),
            data.specifications(),
            data.tags(),
            data.stock() > 10 ? "IN_STOCK" : data.stock() > 0 ? "LOW_STOCK" : "OUT_OF_STOCK",
            data.createdAt()
        );
    }

    private void initializeSampleProducts() {
        // Sample Product 1: MacBook Pro
        products.put(1L, new ProductData(
            1L,
            "MacBook Pro 14",
            "Apple M3 chip with 16GB RAM and 512GB SSD",
            "MBP-14-M3-16-512",
            1999.99,
            1799.99,
            10.0,
            "Electronics",
            "Apple",
            45,
            4.8,
            234,
            List.of("https://cdn.example.com/mbp-1.jpg", "https://cdn.example.com/mbp-2.jpg"),
            Map.of("processor", "Apple M3", "ram", "16GB", "storage", "512GB SSD", "display", "14.2-inch"),
            List.of("laptop", "professional", "featured"),
            LocalDateTime.now().minusDays(30)
        ));

        // Sample Product 2: AirPods Pro
        products.put(2L, new ProductData(
            2L,
            "AirPods Pro (2nd Gen)",
            "Active Noise Cancellation with Adaptive Audio",
            "AIRPODS-PRO-2",
            249.99,
            249.99,
            0.0,
            "Electronics",
            "Apple",
            120,
            4.7,
            890,
            List.of("https://cdn.example.com/airpods-1.jpg"),
            Map.of("type", "In-Ear", "battery", "6 hours", "charging", "USB-C"),
            List.of("audio", "wireless", "featured"),
            LocalDateTime.now().minusDays(15)
        ));

        // Add more sample products...
        for (long i = 3; i <= 50; i++) {
            products.put(i, createSampleProduct(i));
        }
    }

    private ProductData createSampleProduct(Long id) {
        String[] categories = {"Electronics", "Clothing", "Books", "Home & Garden"};
        String[] brands = {"Apple", "Samsung", "Sony", "Nike", "Adidas"};
        
        return new ProductData(
            id,
            "Product " + id,
            "Description for product " + id,
            "SKU-" + id,
            99.99 + (id * 10),
            id % 3 == 0 ? 89.99 + (id * 10) : 99.99 + (id * 10),
            id % 3 == 0 ? 10.0 : 0.0,
            categories[(int) (id % categories.length)],
            brands[(int) (id % brands.length)],
            (int) (id * 5),
            4.0 + (id % 10) / 10.0,
            (int) (id * 10),
            List.of("https://cdn.example.com/product-" + id + ".jpg"),
            Map.of("feature1", "value1", "feature2", "value2"),
            List.of("sample"),
            LocalDateTime.now().minusDays(id)
        );
    }

    private record ProductData(
        Long id,
        String name,
        String description,
        String sku,
        Double price,
        Double salePrice,
        Double discount,
        String category,
        String brand,
        Integer stock,
        Double rating,
        Integer reviewCount,
        List<String> images,
        Map<String, String> specifications,
        List<String> tags,
        LocalDateTime createdAt
    ) {}
}
