# Preciazo Platform — RESTful Web Services

Modular **Java 27 / Spring Boot 4.1.2** backend for **Preciazo** (PeruTech — UPC 1ASI0729), built with **Domain-Driven Design (DDD)**, **CQRS**, **Spring Security + JWT (`jjwt 0.13.0`)**, **Spring Data JPA / MySQL 8.4**, **OpenAPI 3.1 (Swagger UI)**, localized RFC 9457 `ProblemDetail` (`en_US` default, `es`), and **OSRM (OpenStreetMap)** external routing integration.

## Organization Repositories
- **Backend (this repo):** `Open-Source-1ASI0729-2620-7750/preciazo-platform`
- **Frontend Web App (Angular 22):** `Open-Source-1ASI0729-2620-7750/preciazo-web-app`
- **Landing Page:** `Open-Source-1ASI0729-2620-7750/preciazo-landing-page`
- **Technical Report & C4 Architecture:** `Open-Source-1ASI0729-2620-7750/preciazo-report`

## Bounded Contexts Implemented (7)
1. **Identity and Access (`iam`):** `POST /api/v1/authentication/sign-up`, `POST /api/v1/authentication/sign-in`, `GET /api/v1/roles`, `GET /api/v1/users/me`, `GET /api/v1/users`, `GET /api/v1/users/{id}` (BCrypt + stateless Bearer JWT + CORS + startup role seeding and profile-gated demo accounts).
2. **Shopping Planning (`shopping`):** `POST/GET /api/v1/shopping-lists`, `GET /api/v1/shopping-lists/{id}` (ETag), `GET/POST/PATCH/DELETE /items`, `GET/PATCH /budget` (owner-enforced).
3. **Catalog & Pricing (`catalog`):** `GET /api/v1/catalog/products`, `GET /api/v1/catalog/stores`, `GET /api/v1/catalog/deals`, `GET /api/v1/catalog/compare`.
4. **Merchant Management (`merchant`):** `GET/PUT /api/v1/merchant/store`, `GET/POST/PATCH /api/v1/merchant/inventory`, `GET/POST/DELETE /api/v1/merchant/promotions`.
5. **Community Price Verification (`verification`):** `GET/POST /api/v1/verifications`, `POST /api/v1/verifications/{id}/confirm`, `POST /api/v1/verifications/{id}/reject`.
6. **Route Planning (`routing`):** `POST /api/v1/routes/optimize` powered by external **OSRM OpenStreetMap API** with deterministic Haversine fallback.
7. **Analytics & Engagement (`analytics`):** `GET /api/v1/analytics/merchant-summary`.

## Access and deployment

- Public registration accepts one role: `ROLE_BUYER` or `ROLE_MERCHANT`. Omitting the role defaults to buyer.
- Merchants create or update their own store with `PUT /api/v1/merchant/store`. Reads, inventory, promotions and analytics use the signed-in merchant's store. A merchant without a store gets HTTP 404 on store-dependent operations.
- Cloud and production require a new `JWT_SECRET` of at least 32 UTF-8 bytes. Configure it before deployment. Users with tokens signed by the former secret must sign in again after rotation. Local runs without a secret generate a process-local key.
- Configure `PRECIAZO_ADMIN_EMAIL` only if an existing, verified account should retain its persisted administrator role. This setting does not grant the role to an account.
- Demo credentials are usable only in the `demo` or `test` profile, excluding `cloud` and `prod`. For local demos backed by MySQL, set `SPRING_PROFILES_ACTIVE=dev,demo`. Demo accounts already present in cloud storage are blocked and their records are retained.
- `pendingCommunityVerifications` is null until community reports link to a stable store identifier.

## Seeded Test Accounts (Demo / Swagger / QA)
| Segment | Role | Email | Password |
| :--- | :--- | :--- | :--- |
| Independent Buyer | `ROLE_BUYER` | `carlos.mendoza@preciazo.pe` | `Preciazo2026!` |
| Retail Merchant | `ROLE_MERCHANT` | `alberto.ramos@preciazo.pe` | `Preciazo2026!` |
| Platform Admin | `ROLE_ADMIN`, `ROLE_BUYER`, `ROLE_MERCHANT` | `admin@preciazo.pe` | `Preciazo2026!` |

## Build & Verification (Java 27)
```powershell
.\mvnw.cmd clean verify
```
Runs **automated unit and integration/acceptance tests** (including `PreciazoEndToEndApiTest`, `ShoppingListApiTest`, and `BackendHttpTest`) against H2 in MySQL mode and packages `target/preciazo-platform-2.0.0.jar`.

## Local Execution & Documentation
- Health: `http://localhost:8080/actuator/health`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI (with `bearerAuth`): `http://localhost:8080/swagger-ui/index.html`
