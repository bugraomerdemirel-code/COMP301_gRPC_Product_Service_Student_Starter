package com.example.product.repository;

import com.example.product.Product;
import java.util.List;
import java.util.Optional;

public class ProductRepository {
    private final List<Product> products = List.of(
        product(101, "Keyboard", "USB keyboard", 40, true, "Electronics", 4.5f),
        product(102, "Monitor", "27 inch display", 240, false, "Electronics", 4.7f),
        product(103, "Dune", "Science fiction novel", 12, true, "Books", 4.9f),
        product(104, "Desk lamp", "LED lamp", 25, true, "Home", 4.2f),
        product(105, "Backpack", "Laptop backpack", 55, false, "Accessories", 4.1f),
        product(106, "Mouse pad", "Large desk mat", 10, true, "Accessories", 4.3f),
        product(107, "Mug", "Ceramic mug", 8, true, "Home", 4.6f)
    );

    private static Product product(int id, String name, String description, double price,
                                   boolean available, String category, float rating) {
        return Product.newBuilder()
            .setProductId(id).setName(name).setDescription(description)
            .setPrice(price).setAvailable(available).setCategory(category)
            .setRating(rating).build();
    }

    public Optional<Product> findById(int productId) {
        return products.stream().filter(p -> p.getProductId() == productId).findFirst();
    }

    public List<Product> findAll() {
        return products;
    }

    public List<Product> findAvailable() {
        return products.stream().filter(Product::getAvailable).toList();
    }
}
