# Spring Boot Caching Strategies Demo

This project demonstrates common caching patterns in System Design using Spring Boot and Redis. It simulates a high-latency database to showcase the performance benefits of caching.

## Architecture

```mermaid
graph TD
    Client[Client / API] -->|HTTP Requests| Controller[ProductController]
    Controller --> Service[ProductService]
    
    subgraph Caching Logic
        Service -->|1. Check Cache| Redis[(Redis Cache)]
        Redis -->|Hit| Service
        Redis -->|Miss| Service
    end
    
    Service -->|2. If Miss, Fetch from DB| DB[(Simulated Slow DB)]
    DB -->|Return Data| Service
    Service -->|3. Populate Cache| Redis
    
    style DB fill:#ff9999,stroke:#333,stroke-width:2px
    style Redis fill:#99ff99,stroke:#333,stroke-width:2px
```

## Key Concepts Demonstrated

1.  **Cache-Aside Pattern**:
    *   The application first checks the cache.
    *   If data is found (**Cache Hit**), it's returned immediately (~10ms).
    *   If not found (**Cache Miss**), it fetches from the DB (~3000ms) and updates the cache.
    
2.  **Write-Through / Cache Update**:
    *   When data is updated, the cache is also updated to ensure consistency (`@CachePut`).

3.  **Cache Eviction**:
    *   When data is deleted, the corresponding cache entry is removed (`@CacheEvict`).

## Prerequisites
*   Java 17+
*   Docker (for Redis)
*   Maven

## Getting Started

1.  **Start Redis Infrastructure**:
    ```bash
    docker-compose up -d
    ```

2.  **Run the Application**:
    ```bash
    mvn spring-boot:run
    ```
    The application will start on port **8081**.

3.  **Run Verification Script**:
    ```bash
    chmod +x verify.sh
    ./verify.sh
    ```

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/products/{id}` | Fetch product (Cacheable) |
| `PUT` | `/api/products/{id}` | Update product (Updates Cache) |
| `DELETE` | `/api/products/{id}` | Delete product (Evicts Cache) |
| `POST` | `/api/products/clear-cache` | Clear all cache |

## Performance Comparison

| Operation | Without Cache | With Cache |
| :--- | :--- | :--- |
| Read | ~3000 ms | ~20 ms |
