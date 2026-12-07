# Stock Alerts Distributed

Distributed stock alert system for a final project.
Users create one-shot alert rules (symbol, condition, threshold).
System fetches prices from Finnhub, evaluates rules and stores triggered alerts.
Prefer clear, readable code over clever code.

## Read first
- `docs/01-context.md` — overview, users, constraints
- `docs/02-requirements.md` — FR-* and NFR-* requirements
- `docs/03-use-cases.md` — UC-1 … UC-9 with Given/When/Then scenarios
- `docs/04-architecture.md` — services, events, REST APIs, data ownership, deployment
- `docs/05-design-patterns.md` — design patterns to implement and where

If a request conflicts with these docs, tell me before modifying code.

## Stack
- Java 25, Spring Boot 4.x, Maven multi-module project with the wrapper (`./mvnw`) at the root
- RabbitMQ (Spring AMQP), one topic exchange `stock-alerts`; events are records serialized as JSON
- PostgreSQL (one database per service that stores data), Spring Data JPA
- Thymeleaf web page served by watchlist-service
- JUnit 5 + Mockito (unit tests), Cucumber (acceptance tests), Testcontainers where a real RabbitMQ or PostgreSQL is needed
- Docker Compose for all services, RabbitMQ and databases
- Base package: `com.rv.stockalerts.<service>` (e.g. `com.rv.stockalerts.watchlist`)
- No Lombok. Use records for events, DTOs and form
- JPA entities are regular classes.

## Services
| Module | Port | Database | Notes |
|---|---|---|---|
| watchlist-service | 8081 | watchlist-db | REST API `/api/rules`, Thymeleaf page, publishes rule events |
| market-data-service | 8082 | none | Polls Finnhub every 30 s for active symbols, publishes `price.updated` |
| alert-evaluation-service | 8083 | none (in memory) | Loads ACTIVE rules from watchlist at startup, publishes `alert.triggered` |
| notification-service | 8084 | notification-db | Stores alerts, REST API `/api/alerts` |

Shared message contracts (events, exchange/routing-key constants, base listener, JSON converter) live in the `messaging-contracts` module.
Sample usernames: alice, bob, carol.

## Configuration
- Finnhub key: environment variable `FINNHUB_API_KEY`, read from `.env` by Docker Compose. Never put it elsewhere.
- Polling interval configurable, default 30 seconds.

## Commands
- Build and test everything: `./mvnw test`
- Run everything: `docker compose up --build` → http://localhost:8081, RabbitMQ UI at http://localhost:15672

## Rules
1. Respect service boundaries: a service never reads another service's database. Share data only through events and the REST APIs in `docs/04-architecture.md`.
2. Mark each design pattern with a comment on its main type: `// PATTERN: <Name> — <reason>`.
3. Every public service method gets unit tests (success and at least one failure case).
4. Every use case gets one Cucumber feature file in the service that owns it: `src/test/resources/features/UCn_<name>.feature`.
5. Tests must never call the real Finnhub API. Mock the price client.
6. Run `./mvnw test` after changes and fix failures before saying you're done.
7. Don't add dependencies without explaining why.
8. Don't edit files in `docs/`.
9. End each task with a suggested commit message.