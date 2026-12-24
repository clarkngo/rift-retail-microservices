# RiftRetail

Wild Rift–themed microservices demo: item catalog, stock, purchases (Feign + Kafka), and a herald consumer.


## Animated prototype

[Brick Town](https://clarkngo.github.io/animation-styles/brick-town/) turns the services into a toy-brick town. Buying an item plays the real `CheckoutService` flow: the Feign calls, the stock check, the save, the Kafka event and the herald's announcement. Switch Kafka off to see the purchase saved without the announcement.

## Prerequisites

| Tool | Notes |
|------|--------|
| **Java 21** | `java -version` should report 21.x |
| **Maven 3.9+** | `mvn -version` |
| **Docker Desktop** (or Docker Engine + Compose) | For PostgreSQL and Kafka; **leave Docker Desktop running** while you use Compose |

## 1. Start infrastructure

From the repository root:

```bash
docker compose up -d
```

This creates the **`rift-network`** network and starts:

- **PostgreSQL 16** — `rift_item_db` on host port **5433**, `rift_stock_db` on **5434**, `rift_purchase_db` on **5435**
- **Kafka** (Bitnami) — **localhost:9092**

Check containers:

```bash
docker compose ps
```

Wait until the Postgres healthchecks are healthy if you see startup errors in the apps.

## 2. Build the applications

```bash
mvn -DskipTests package
```

Modules: `common-events`, `item-service`, `stock-service`, `purchase-service`, `herald-service`, `summoner-ui`.

## 3. Run services locally

Run each Spring Boot app in its own terminal (order matters the first time so seed data exists before purchases):

1. **item-service** (8081) — seeds the catalog  
2. **stock-service** (8082) — seeds stock for item IDs 1–5  
3. **purchase-service** (8083) — calls item + stock over HTTP  
4. **herald-service** (8084) — listens on Kafka for purchase events  

Using Maven from the repo root:

`purchase-service` and `herald-service` depend on the `common-events` module; use **`-am`** (also-make) so Maven builds that sibling in the same reactor (or run `mvn install -DskipTests` once from the root).

```bash
mvn -pl item-service spring-boot:run
```

```bash
mvn -pl stock-service spring-boot:run
```

```bash
mvn -pl purchase-service -am spring-boot:run
```

```bash
mvn -pl herald-service -am spring-boot:run
```

**Summoner shop UI** (browser cockpit; proxies the APIs above — no CORS setup):

```bash
mvn -pl summoner-ui spring-boot:run
```

Open **http://localhost:8090** to browse the catalog, see stock, and run checkouts.

Alternatively, run the built JARs:

```bash
java -jar item-service/target/item-service-1.0.0-SNAPSHOT.jar
# …same pattern for other modules
```

### Service ports

| Service | Port |
|---------|------|
| item-service | 8081 |
| stock-service | 8082 |
| purchase-service | 8083 |
| herald-service | 8084 |
| summoner-ui | 8090 |

Default URLs in `purchase-service` point at `http://localhost:8081` and `http://localhost:8082`. Override in `purchase-service/src/main/resources/application.yml` under `riftretail.clients` if needed.

## 4. Try it

With **summoner-ui** running, use the browser at **http://localhost:8090** for the same flows (refresh catalog, checkout, JSON result panel).

List items:

```bash
curl -s http://localhost:8081/items
```

Buy item `1` for summoner `123`:

```bash
curl -s -X POST http://localhost:8083/purchases \
  -H "Content-Type: application/json" \
  -d '{"summonerId":123,"itemId":1}'
```

In the **herald-service** terminal you should see a log line like:

`ANNOUNCEMENT: Summoner 123 has acquired [Infinity Edge]!`

If stock is depleted for an item, purchase returns **400** with reason **`Not Enough Gold/Stock`**.

## 5. Stop infrastructure

```bash
docker compose down
```

Add `-v` to remove Postgres and Kafka data volumes (fresh DBs next time).

## Troubleshooting

- **`Could not find artifact com.riftretail:common-events`** — from the repo root, either run **`mvn -pl herald-service -am spring-boot:run`** (same for **purchase-service** with `-am`), or install the library once: **`mvn -pl common-events install -DskipTests`**, then your original `-pl` command works. Plain **`mvn -pl herald-service spring-boot:run`** does not build sibling modules, so the dependency is missing from `~/.m2`.
- **`Cannot connect to the Docker daemon` / `docker.sock`** — start **Docker Desktop** (or your Docker/Colima engine) and wait until it is fully running; confirm with `docker info`. On macOS the CLI often uses `~/.docker/run/docker.sock`.
- **Connection refused to Postgres** — ensure `docker compose up -d` finished and ports 5433–5435 are not used by something else.
- **Kafka connection errors** — confirm Kafka is up (`docker compose ps`) and `spring.kafka.bootstrap-servers` is `localhost:9092` for apps running on the host.
- **Empty or wrong stock** — stock is seeded for item IDs **1–5** matching the catalog seed order; if you wiped only one database, re-seed or align IDs.
- **No herald message** — ensure herald started **after** Kafka, and purchase-service logs show the event being sent without errors.

For architecture and service roles, see **PROJECT_SPEC.md**.
