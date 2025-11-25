package com.example.caching.service;

import com.example.caching.model.Product;
import com.example.caching.repository.SimulatedSlowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final SimulatedSlowRepository repository;

    public ProductService(SimulatedSlowRepository repository) {
        this.repository = repository;
    }

    // Cache-Aside: Check cache first. If missing, execute method (slow DB call) and
    // cache result.
    @Cacheable(value = "products", key = "#id")
    public Product getProductById(String id) {
        log.info("Fetching product {} from DB (Cache Miss)", id);
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Write-Through / Update: Update the DB and update the cache with the new
    // value.
    @CachePut(value = "products", key = "#product.id")
    public Product updateProduct(Product product) {
        log.info("Updating product {} in DB and Cache", product.getId());
        return repository.save(product);
    }

    // Cache Eviction: Remove from DB and remove from cache.
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(String id) {
        log.info("Deleting product {} from DB and Cache", id);
        repository.deleteById(id);
    }

    // Clear entire cache
    @CacheEvict(value = "products", allEntries = true)
    public void clearCache() {
        log.info("Clearing all products cache");
    }
}
