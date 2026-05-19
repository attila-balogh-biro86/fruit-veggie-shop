# Fruit & Vegetable Shop — Spring Boot Skeleton

A Spring Boot 3 / Java 21 skeleton for a produce-shop catalog service. The project demonstrates a **hexagonal (ports & adapters) architecture** with light DDD tactical patterns, an H2 in-memory database with Flyway-managed DDL, and OAuth2/OIDC resource-server security backed by Keycloak.

This is intentionally a *skeleton*, not a finished product. It contains one bounded context (`catalog`) end-to-end so that every layer of the architecture is visible.

---

## Stack

| Concern         | Choice                                                 |
|-----------------|--------------------------------------------------------|
| Language        | Java 21                                                |
| Framework       | Spring Boot 3.4                                        |
| Build           | Maven                                                  |
| Database        | H2 (in-memory, PostgreSQL-compatible mode)             |
| Schema mgmt     | Flyway — versioned `db/migration/V*.sql`               |
| Persistence     | Spring Data JPA / Hibernate (`ddl-auto=validate`)      |
| Security        | Spring Security — OAuth2 Resource Server (JWT)         |
| Identity        | Keycloak 25, run via Docker Compose, realm auto-import |
| Tests           | spring-boot-starter-test, spring-security-test         |

---

## Architecture

### Hexagonal layout per bounded context

```
catalog/
├── domain/                          ← pure domain, no Spring, no JPA
│   ├── model/                       Aggregate (Product) + value objects (Money, StockQuantity, ProductId)
│   └── port/
│       ├── in/                      Inbound ports — use case interfaces (driven by adapters)
│       └── out/                     Outbound ports — SPI interfaces the domain depends on
├── application/                     Use case implementations (orchestration), transaction boundary
└── adapter/
    ├── in/web/                      REST adapter — controllers, DTOs, web mappers
    └── out/persistence/             JPA adapter — entity, Spring Data repo, persistence mapper
```

Dependency rule: **everything points inward toward the domain.** The application layer depends on domain ports; adapters depend on the application and on outbound ports. The domain depends on nothing Spring-specific.

### DB-first / bottom-up modelling

The brief asked for *bottom-to-top* DB mapping, so:

1. SQL DDL (`src/main/resources/db/migration/V1__init_schema.sql`) is the **source of truth** for the schema.
2. Flyway applies migrations at startup.
3. JPA entities map to that schema, and Hibernate runs in `ddl-auto: validate` mode — it will fail fast if the entities and schema drift apart.

### DDD tactical patterns used

- **Aggregate root**: `Product` — only entry point for mutation; all invariants enforced in its methods.
- **Value objects** (immutable, equality by value): `ProductId`, `Money`, `StockQuantity`, `ProductCategory`.
- **Repository** as an outbound port (`ProductRepository`) defined by the domain; implemented by the JPA adapter (`ProductPersistenceAdapter`). The domain never sees JPA.
- **Use cases** as inbound ports (`ManageProductUseCase`, `QueryProductUseCase`) — controllers depend on these, not on the service class.

### Security model

The service is an **OAuth2 Resource Server**. It validates JWT bearer tokens issued by Keycloak via the standard OIDC discovery flow (`issuer-uri`). Authorization is **scope-based**:

- `catalog.read` → required for `GET /api/v1/products/**`
- `catalog.write` → required for `POST`, `PUT`, `DELETE`

Enforced with `@PreAuthorize("hasAuthority('SCOPE_<name>')")` on controller methods.

Permitted without auth: `/actuator/health`, `/actuator/info`, `/h2-console/**` (local dev only).

---

## Running locally

### Prerequisites

- JDK 21
- Maven 3.9+ (or use your IDE's bundled Maven)
- Docker + Docker Compose (for Keycloak)

### 1. Start Keycloak

```bash
docker compose up -d keycloak
```

This launches Keycloak on **http://localhost:8081** and imports the `produce-shop` realm from `keycloak/produce-shop-realm.json`. Admin console: <http://localhost:8081> (user `admin` / password `admin`).

The realm ships with:

| Item              | Value                                       |
|-------------------|---------------------------------------------|
| Realm             | `produce-shop`                              |
| Issuer URI        | `http://localhost:8081/realms/produce-shop` |
| Public client     | `produce-shop-cli` (direct access grants)   |
| Default scope     | `catalog.read`                              |
| Optional scope    | `catalog.write` (request explicitly)        |
| User `alice` / `alice` | read-only                              |
| User `bob` / `bob`     | read + write (requests `catalog.write`)|

### 2. Start the application

```bash
mvn spring-boot:run
```

App on **http://localhost:8080**. H2 console: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:produce`, user `sa`, no password).

### 3. Get a token

Read-only token (alice):

```bash
curl -s -X POST http://localhost:8081/realms/produce-shop/protocol/openid-connect/token \
  -d grant_type=password \
  -d client_id=produce-shop-cli \
  -d username=alice \
  -d password=alice \
  -d scope=openid | jq -r .access_token
```

Read + write token (bob, with `catalog.write` scope explicitly requested):

```bash
curl -s -X POST http://localhost:8081/realms/produce-shop/protocol/openid-connect/token \
  -d grant_type=password \
  -d client_id=produce-shop-cli \
  -d username=bob \
  -d password=bob \
  -d 'scope=openid catalog.write' | jq -r .access_token
```

### 4. Call the API

```bash
TOKEN=...   # paste from step 3

# List products
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/products | jq

# List only fruit
curl -s -H "Authorization: Bearer $TOKEN" 'http://localhost:8080/api/v1/products?category=FRUIT' | jq

# Create a product (needs catalog.write — use bob's token)
curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -X POST http://localhost:8080/api/v1/products \
  -d '{
        "name": "Cucumber",
        "description": "English cucumber",
        "category": "VEGETABLE",
        "price": 0.80,
        "currency": "EUR",
        "stock": 120
      }' | jq
```

A request without a token returns `401`. A read-only token hitting a write endpoint returns `403`.

---

## REST endpoints

| Method | Path                          | Scope            | Description           |
|--------|-------------------------------|------------------|-----------------------|
| GET    | `/api/v1/products`            | `catalog.read`   | List, filter by `?category=FRUIT\|VEGETABLE` |
| GET    | `/api/v1/products/{id}`       | `catalog.read`   | Fetch by id           |
| POST   | `/api/v1/products`            | `catalog.write`  | Create                |
| PUT    | `/api/v1/products/{id}`       | `catalog.write`  | Partial update        |
| DELETE | `/api/v1/products/{id}`       | `catalog.write`  | Delete                |

---

## Project layout

```
fruit-veggie-shop/
├── pom.xml
├── docker-compose.yml
├── keycloak/
│   └── produce-shop-realm.json          ← auto-imported on startup
└── src/
    ├── main/
    │   ├── java/com/construo/shop/
    │   │   ├── ProduceShopApplication.java
    │   │   ├── config/SecurityConfig.java
    │   │   └── catalog/                  ← bounded context (hexagonal)
    │   │       ├── domain/
    │   │       │   ├── model/            Product, ProductId, Money, StockQuantity, ProductCategory
    │   │       │   └── port/
    │   │       │       ├── in/           ManageProductUseCase, QueryProductUseCase
    │   │       │       └── out/          ProductRepository
    │   │       ├── application/          ProductService, ProductNotFoundException
    │   │       └── adapter/
    │   │           ├── in/web/           ProductController, DTOs, mapper, exception handler
    │   │           └── out/persistence/  JPA entity, Spring Data repo, persistence adapter, mapper
    │   └── resources/
    │       ├── application.yml
    │       └── db/migration/
    │           ├── V1__init_schema.sql
    │           └── V2__seed_data.sql
    └── test/java/com/construo/shop/
        └── ProduceShopApplicationTests.java
```

---

## What's intentionally NOT here

This is a 3-hour exercise skeleton, so the following are deliberately out of scope:

- Other bounded contexts (orders, customers, inventory beyond simple stock).
- Domain events / outbox.
- Production-grade DB (Postgres). H2 in PostgreSQL mode is used so the DDL transfers cleanly later.
- Full integration tests against a Testcontainers Keycloak.
- Production hardening of Keycloak (real client secrets, HTTPS, no `start-dev`).
- API documentation (OpenAPI/Swagger) — easy to add via `springdoc-openapi-starter-webmvc-ui`.

---

## Extending the skeleton

- **Add a new bounded context** → create a sibling package (e.g. `com.construo.shop.orders`) with the same `domain/application/adapter` shape. Keep cross-context calls going through ports.
- **Swap H2 for Postgres** → change `datasource.url`, drop H2 dependency, add `org.postgresql:postgresql`. The Flyway scripts are already PostgreSQL-flavoured.
- **Add roles instead of scopes** → register a `JwtAuthenticationConverter` bean in `SecurityConfig` that reads `realm_access.roles` from the JWT, and switch `@PreAuthorize` to `hasRole(...)`.
