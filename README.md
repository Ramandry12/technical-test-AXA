# Product Catalog Management

Full-stack **Product Management** application built with **Spring Boot 3 (Java 21)**, **React 19 + TypeScript + Tailwind CSS (Vite / Bun)**, **PostgreSQL 16**, **Redis 7**, **Swagger/OpenAPI 3**, and **Docker Compose**.

## Quick Access URLs (when running)

| Service | URL |
|---|---|
| **Frontend (React UI)** | http://localhost:3000 |
| **Swagger UI (API Docs)** | http://localhost:8080/swagger-ui.html |
| **OpenAPI 3 Spec (JSON)** | http://localhost:8080/v3/api-docs |
| **Actuator Health Check** | http://localhost:8080/actuator/health |

### Using Swagger UI with JWT
1. Open http://localhost:8080/swagger-ui.html.
2. Call `POST /api/auth/register` or `POST /api/auth/login` and copy the `token` field from the response.
3. Click **Authorize** (top-right button), paste the token into `bearerAuth`, and click **Authorize**.
4. You can now execute all `/api/products/**` endpoints directly from Swagger UI.

---

## Features & Assessment Coverage

| Category | Requirement | Implementation |
|---|---|---|
| Core | Authentication & Authorization | `POST /api/auth/register` & `POST /api/auth/login`, BCrypt hashing, stateless **JWT** via Spring Security |
| Core | Product CRUD | `Product { id: int, name: String, description: String, price: BigDecimal, createdAt: Date }` |
| Core | Search & Filtering | `GET /api/products?name=&minPrice=&maxPrice=` and `GET /api/products/search` (JPA Specifications) |
| Core | Data Validation | Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@Digits`, `@Size`, `@Email`) |
| Core | Logging & Exception Handling | **Log4j2** (`spring-boot-starter-log4j2`) + centralized `@RestControllerAdvice` returning consistent JSON error payloads |
| Core | Frontend | React + TypeScript + Tailwind CSS (Login/Register, Product list, Search/Filter, Add/Edit modal, Delete confirmation) |
| Core | API Documentation | **Swagger UI / OpenAPI 3** (`springdoc-openapi`) with JWT Bearer auth scheme |
| Middle | Unit Testing & ≥ 60% Coverage | `@WebMvcTest` controller tests, handler unit tests, and end-to-end API test. **JaCoCo** enforces `≥ 60%` on `mvn verify` (current ≈ 86%) |
| Senior | Caching | **Redis** (`products`, `product-search`, 5-minute TTL) with cache eviction on create/update/delete |
| Senior | Asynchronous Programming | `@Async` + `CompletableFuture` end-to-end from controllers to CQRS handlers on a dedicated thread pool |
| Senior | Architecture Pattern | **CQRS** — separated Commands, Queries, Handlers, Mediator Bus (`CommandBus` / `QueryBus`), and Read/Write Repositories |

---

## Architecture (CQRS)

```mermaid
flowchart LR
    UI["React SPA (Nginx :3000)"] -->|REST + JWT| API["Spring Boot API (:8080)"]
    API -->|Command| CB["CommandBus"]
    API -->|Query| QB["QueryBus"]
    CB --> CH["Command Handlers (@Async)"]
    QB --> QH["Query Handlers (@Async)"]
    CH --> WR["ProductWriteRepository"]
    CH -. evict .-> R[("Redis Cache")]
    QH --> QC["ProductQueryCache (@Cacheable)"]
    QC --> R
    QC --> RR["ProductReadRepository + Specifications"]
    WR --> DB[("PostgreSQL")]
    RR --> DB
```

```
backend/src/main/java/com/catalog
├── common/cqrs        # Command, Query, Handlers, CommandBus/QueryBus, SpringCqrsBus
├── common/exception   # Custom exceptions + GlobalExceptionHandler (Log4j2)
├── config             # AsyncConfig, CacheConfig (Redis), OpenApiConfig (Swagger)
├── security           # JwtService, JwtAuthenticationFilter, SecurityConfig
├── domain             # Product, User entities
├── auth               # Register/Login commands, handlers, controller
└── product            # command/, query/, handler/, repository/ (read/write), dto/, controller/
```

---

## How to Run Locally (Docker Compose — 3 Steps)

**Prerequisites:** Docker Desktop (macOS/Windows) or Docker Engine + Compose plugin (Linux).

1. Clone this repository and enter the project directory:
   ```bash
   git clone https://github.com/Ramandry12/technical-test-AXA.git && cd technical-test-AXA
   ```
2. Build and start all services:
   ```bash
   docker compose up -d --build
   ```
3. Open the app:
   - **Frontend:** http://localhost:3000
   - **Swagger UI:** http://localhost:8080/swagger-ui.html

To stop containers: `docker compose down` (add `-v` to wipe the PostgreSQL volume).

> **Note:** PostgreSQL is mapped to host port **5433** by default (`${POSTGRES_PORT:-5433}:5432`) to avoid conflicting with an existing local PostgreSQL instance on `5432`. Inside Docker, the backend connects to `postgres:5432`.

---

## How to Run in Development Mode (Without Docker for App Code)

**Prerequisites:** Java 21, Maven 3.9+, Bun 1.x, Docker (for PostgreSQL & Redis).

1. Start PostgreSQL & Redis:
   ```bash
   docker compose up -d postgres redis
   ```
2. Run the backend (Spring Boot uses `application.properties`):
   ```bash
   cd backend && mvn spring-boot:run
   ```
3. In another terminal, install and start the frontend:
   ```bash
   cd frontend && bun install && bun run dev
   ```
4. Open **http://localhost:3000** (Vite proxies `/api` to `http://localhost:8080`) or **http://localhost:8080/swagger-ui.html**.

---

## Running Tests & Code Coverage

No Docker is required for tests (they use H2 in PostgreSQL mode and an in-memory Spring cache):

```bash
cd backend
mvn verify
```

JaCoCo HTML report: `backend/target/site/jacoco/index.html` (enforces minimum 60% instruction coverage).

---

## API Endpoints

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user (`username`, `email`, `password`) → `201` + JWT |
| `POST` | `/api/auth/login` | Public | Login with `usernameOrEmail` & `password` → `200` + JWT |
| `GET` | `/api/products` | Bearer | List products with optional `name`, `minPrice`, `maxPrice` filters |
| `GET` | `/api/products/search` | Bearer | Explicit search alias with `name`, `minPrice`, `maxPrice` filters |
| `GET` | `/api/products/{id}` | Bearer | Get single product by ID (cached in Redis) |
| `POST` | `/api/products` | Bearer | Create a product (`name`, `description`, `price`) → `201` |
| `PUT` | `/api/products/{id}` | Bearer | Update a product → `200` (evicts cache) |
| `DELETE` | `/api/products/{id}` | Bearer | Delete a product → `204` (evicts cache) |

Example error response format:
```json
{
  "timestamp": "2026-12-24T07:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Input validation failed",
  "path": "/api/products",
  "validationErrors": {
    "price": "Product price must be greater than 0"
  }
}
```

---

## Assumptions

- **Async/await:** Java does not have `async`/`await` keywords; the equivalent used is Spring `@Async` with `CompletableFuture` from controller to handler, backed by a dedicated thread pool (`catalog-async-*`) with `SecurityContext` propagation.
- **Caching:** Redis is used in Docker (`spring.cache.type=redis`). Automated tests use an in-memory cache (`spring.cache.type=simple`). Product list responses are wrapped in a non-final DTO (`ProductListResponse`) for safe typed JSON serialization in Redis.
- **Authorization:** Any authenticated user (`ROLE_USER`) can manage products. Method-level security is enabled so role-based rules can be added easily via `@PreAuthorize`.
- **Database Schema:** Managed with **Flyway** (`V1__init_schema.sql`). `V2__seed_sample_products.sql` inserts 5 sample products so the UI is immediately usable after first launch.
- **Validation:** `name` is required (2–150 chars), `description` is optional (max 1000 chars), `price` is required (`> 0`, max 2 decimals). `createdAt` is assigned automatically by the server and is immutable. Passwords must be 8–100 chars with uppercase, lowercase, number, special character, and no spaces.
- **Configuration & Secrets:** Spring Boot uses `application.properties`. See `.env.example` for all environment variables — always override `JWT_SECRET` (≥ 32 characters) in production.
- **Frontend Serving:** Built with **Bun** and served via **Nginx**, which proxies `/api/` to `http://backend:8080/api/` inside Docker Compose to avoid CORS issues.
