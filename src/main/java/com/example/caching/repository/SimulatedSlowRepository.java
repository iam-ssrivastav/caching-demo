package com.example.caching.repository;

import com.example.caching.model.Product;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class SimulatedSlowRepository {

    private final Map<String, Product> database = new HashMap<>();

    public SimulatedSlowRepository() {
        // Seed some data
        database.put("1", new Product("1", "Laptop", 1200.00, "High performance laptop"));
        database.put("2", new Product("2", "Phone", 800.00, "Smartphone with good camera"));
        database.put("3", new Product("3", "Headphones", 150.00, "Noise cancelling headphones"));
    }

    public Optional<Product> findById(String id) {
        simulateSlowService();
        return Optional.ofNullable(database.get(id));
    }

    public Product save(Product product) {
        simulateSlowService();
        database.put(product.getId(), product);
        return product;
    }

    public void deleteById(String id) {
        simulateSlowService();
        database.remove(id);
    }

    private void simulateSlowService() {
        try {
            Thread.sleep(3000); // 3 seconds delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
