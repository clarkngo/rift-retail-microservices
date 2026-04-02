# RiftRetail: The Summoner's Microservices Ecosystem

## Project Overview
RiftRetail is a high-performance e-commerce engine for Wild Rift items. It uses a mix of synchronous API calls (Feign) for immediate stock checks and asynchronous event-streaming (Kafka) for order fulfillment.

## Tech Stack (2026 Standard)
- **Java 21:** Utilizing Records, Sealed Classes, and Virtual Threads.
- **Spring Boot 4.0:** For modern auto-configuration and native support.
- **Spring Cloud 2025.x (Oakwood):**
  - Gateway (The Front Gate)
  - Eureka (The Scout - Service Discovery)
  - OpenFeign (The Link - Inter-service communication)
- **Database:** PostgreSQL (Per-service sharding).
- **Messaging:** Apache Kafka (The Arcane Stream).
- **Resilience:** Resilience4j (The Guardian Angel - Circuit Breaker).

## Service Definitions

### 1. rift-gateway (Port: 8080)
- **Role:** Entry point for all Summoner requests.
- **Route:** `/items/**` -> item-service, `/purchases/**` -> purchase-service.

### 2. item-service (Port: 8081)
- **Entity:** `Item` (id, name, gold_cost, stats, category).
- **Data:** Pre-seeded with items like *Infinity Edge*, *Guardian Angel*, and *Luden's Echo*.
- **DB:** `rift_item_db`.

### 3. stock-service (Port: 8082)
- **Entity:** `Stock` (id, item_id, quantity).
- **API:** `GET /stock/check?itemId=...` returns `Boolean`.
- **Logic:** Manages the "Shopkeeper's" inventory levels.

### 4. purchase-service (Port: 8083)
- **Logic:** 1. Summoner requests purchase.
  2. Call `stock-service` via Feign to check availability.
  3. If true, save Purchase and emit `PurchaseEvent` to Kafka topic `purchase-topic`.
- **DB:** `rift_purchase_db`.

### 5. herald-service (Port: 8084)
- **Role:** The announcer. 
- **Logic:** Consumes `purchase-topic` and logs: "ANNOUNCEMENT: Summoner 123 has acquired [Item Name]!"