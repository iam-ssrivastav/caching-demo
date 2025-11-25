# Spring Boot Caching Strategies Demo

This project demonstrates common caching patterns in System Design using Spring Boot and Redis. It simulates a high-latency database to showcase the performance benefits of caching.

## Architecture & Flow Diagram

### Cache Miss Flow (Step-by-Step)

````carousel
### Step 1: User Request
The user asks for Product 1. The Service receives the request.

```mermaid
graph LR
    User((User)) -->|GET /products/1| Service[Product Service]
    Service -.-> Redis[(Redis Cache)]
    Service -.-> DB[(Database)]
    style User fill:#f9f,stroke:#333
    style Service fill:#ff9,stroke:#333
```

<!-- slide -->

### Step 2: Cache Check (Miss)
The Service checks Redis. **Redis returns NULL** (Cache Miss).

```mermaid
graph LR
    User((User)) --- Service[Product Service]
    Service -->|1. GET products::1| Redis[(Redis Cache)]
    Redis -->|NULL| Service
    Service -.-> DB[(Database)]
    style Redis fill:#ff9999,stroke:#333
```

<!-- slide -->

### Step 3: Database Fetch (Slow)
Since cache missed, Service fetches from DB. **This takes 3 seconds.**

```mermaid
graph LR
    User((User)) --- Service[Product Service]
    Service --- Redis[(Redis Cache)]
    Service -->|2. SELECT * FROM products| DB[(Database)]
    DB -->|Return Product| Service
    style DB fill:#ff9999,stroke:#333
```

<!-- slide -->

### Step 4: Populate Cache
Service saves the data in Redis for next time (TTL 10m).

```mermaid
graph LR
    User((User)) --- Service[Product Service]
    Service -->|3. SET products::1| Redis[(Redis Cache)]
    Service --- DB[(Database)]
    style Redis fill:#99ff99,stroke:#333
```

<!-- slide -->

### Step 5: Return to User
Finally, the data is returned to the user.

```mermaid
graph LR
    Service[Product Service] -->|4. Return JSON| User((User))
    Service --- Redis[(Redis Cache)]
    Service --- DB[(Database)]
    style User fill:#99ff99,stroke:#333
```
````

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
