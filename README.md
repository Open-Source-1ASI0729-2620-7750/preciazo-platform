# Preciazo Platform — RESTful Web Services

Modular **Java 27 / Spring Boot 4.1.2** backend for **Preciazo** (PeruTech — UPC 1ASI0729), built with **Domain-Driven Design (DDD)**, **CQRS**, **Spring Security + JWT (`jjwt 0.13.0`)**, **Spring Data JPA / MySQL 8.4**, **OpenAPI 3.1 (Swagger UI)**, localized RFC 9457 `ProblemDetail` (`en_US` default, `es`), and **OSRM (OpenStreetMap)** external routing integration.

## Organization Repositories
- **Backend (this repo):** `Open-Source-1ASI0729-2620-7750/preciazo-platform`
- **Frontend Web App (Angular 22):** `Open-Source-1ASI0729-2620-7750/preciazo-web-app`
- **Landing Page:** `Open-Source-1ASI0729-2620-7750/preciazo-landing-page`
- **Technical Report & C4 Architecture:** `Open-Source-1ASI0729-2620-7750/preciazo-report`

## Bounded Contexts Implemented (7)
1. **Identity and Access (`iam`):** `POST /api/v1/authentication/sign-up`, `POST /api/v1/authentication/sign-in`, `GET /api/v1/roles`, `GET /api/v1/users/me`, `GET /api/v1/users`, `GET /api/v1/users/{id}` (BCrypt + stateless Bearer JWT + CORS + startup role/demo user seeding).
2. **Shopping Planning (`shopping`):** `POST/GET /api/v1/shopping-lists`, `GET /api/v1/shopping-lists/{id}` (ETag), `GET/POST/PATCH/DELETE /items`, `GET/PATCH /budget` (owner-enforced).
3. **Catalog & Pricing (`catalog`):** `GET /api/v1/catalog/products`, `GET /api/v1/catalog/stores`, `GET /api/v1/catalog/deals`, `GET /api/v1/catalog/compare`.
4. **Merchant Management (`merchant`):** `GET/PUT /api/v1/merchant/store`, `GET/POST/PATCH /api/v1/merchant/inventory`, `GET/POST/DELETE /api/v1/merchant/promotions`.
5. **Community Price Verification (`verification`):** `GET/POST /api/v1/verifications`, `POST /api/v1/verifications/{id}/confirm`, `POST /api/v1/verifications/{id}/reject`.
6. **Route Planning (`routing`):** `POST /api/v1/routes/optimize` powered by external **OSRM OpenStreetMap API** with deterministic Haversine fallback.
7. **Analytics & Engagement (`analytics`):** `GET /api/v1/analytics/merchant-summary`.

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
Runs **30 automated unit and integration/acceptance tests** (including `PreciazoEndToEndApiTest`, `ShoppingListApiTest`, and `BackendHttpTest`) against H2 in MySQL mode and packages `target/preciazo-platform-1.0.0.jar`.

## Local Execution & Documentation
- Health: `http://localhost:8080/actuator/health`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI (with `bearerAuth`): `http://localhost:8080/swagger-ui/index.html`
