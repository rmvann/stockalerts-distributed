# Stock Alerts Distributed

A distributed stock alert system. Users create one-shot alert rules (symbol, condition, threshold);
the system fetches prices from [Finnhub](https://finnhub.io), evaluates the rules and stores the alerts that trigger.

Four Spring Boot services talk to each other through RabbitMQ events, plus a few REST calls.
The event contracts all services share live in one library module, `messaging-contracts`.
Each service that stores data has its own PostgreSQL database. Design documents are in [`docs/`](docs).

## Services

| Service | Port | Database | Job |
|---|---|---|---|
| `watchlist-service` | 8081 | `watchlist-db` | Owns the rules. REST API `/api/rules` and the web page |
| `market-data-service` | 8082 | none | Every 30 s, fetches prices from Finnhub for symbols with ACTIVE rules and publishes `price.updated` |
| `alert-evaluation-service` | 8083 | none (in memory) | Keeps a copy of the rules, checks each price against them, publishes `alert.triggered` |
| `notification-service` | 8084 | `notification-db` | Stores and logs alerts. REST API `/api/alerts` |

All events go through one topic exchange, `stock-alerts`, as JSON. The event records, the exchange and
routing-key constants, the base listener and the JSON converter are defined once in `messaging-contracts`;
each service declares only its own queues and bindings:

| Event | Publisher | Consumer queue(s) |
|---|---|---|
| `rule.changed`, `rule.deleted` | watchlist | `alert-evaluation.rules` |
| `price.updated` | market-data | `alert-evaluation.prices` |
| `alert.triggered` | alert-evaluation | `notification.alerts`, `watchlist.alerts` |

## Prerequisites

- **Docker** with Docker Compose (Docker Desktop is fine)
- **JDK 25 or newer** to build and run the tests on your machine. Maven is not needed; the project uses the Maven wrapper `./mvnw`.
- A free **Finnhub API key**: sign up at <https://finnhub.io/register>

## Setup

Create a `.env` file in the project root with your Finnhub key (it's in `.gitignore`, so it is never committed):

```bash
cp .env.example .env
```

Then edit `.env`:

```
FINNHUB_API_KEY=your_key_here
```

Docker Compose reads this file automatically. The key is only read from this environment variable and
is sent to Finnhub in the `X-Finnhub-Token` header, so it never appears in code, configuration files or URLs.

## Running

```bash
docker compose up --build
```

The first build takes a few minutes while Maven downloads dependencies. Once all containers are healthy:

| What | URL |
|---|---|
| Web page | <http://localhost:8081> |
| RabbitMQ management UI | <http://localhost:15672> (user `guest`, password `guest`) |

Using the page:

1. Pick a user: **alice**, **bob** or **carol** (there is no login).
2. Create a rule, for example `AAPL`, *price below*, `180`.
3. Prices are fetched every 30 seconds. When a rule's condition is met, it moves to **Triggered rules** and an
   alert appears under **Alerts**. The page reloads itself every 15 seconds.
4. Pause, resume, delete or re-activate rules, and dismiss alerts, with the buttons next to them.

Conditions:
- **price above**: price ≥ threshold
- **price below**: price ≤ threshold
- **percent change**: the price has moved at least *threshold* % from the previous close, up or down

To stop everything: `docker compose down`. Add `-v` to also delete the databases.

## Configuration

Set these in `.env` or the environment:

| Variable | Default | Meaning |
|---|---|---|
| `FINNHUB_API_KEY` | (required) | Finnhub API key |
| `POLLING_INTERVAL` | `30s` | Time between price-fetching rounds |

Other settings are in each service's `src/main/resources/application.properties`. The Finnhub limit is one
of them: `finnhub.max-calls-per-minute=55` keeps the service below Finnhub's free-tier limit of 60 calls per minute,
counting retries. Symbols that don't fit in a round are fetched in the next one.

## REST API

Watchlist Service (`http://localhost:8081`):

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/rules` | Create a rule: `{"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":180}` |
| `GET` | `/api/rules?username=alice` | A user's rules |
| `PATCH` | `/api/rules/{id}/status` | Pause, resume or re-activate: `{"status":"PAUSED"}` or `{"status":"ACTIVE"}` |
| `DELETE` | `/api/rules/{id}` | Delete a rule |
| `GET` | `/api/rules/active-symbols` | Symbols with at least one ACTIVE rule |
| `GET` | `/api/rules/active` | All ACTIVE rules |

Notification Service (`http://localhost:8084`):

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/alerts?username=alice` | A user's alerts, newest first |
| `DELETE` | `/api/alerts/{id}` | Dismiss an alert |

Example:

```bash
curl -X POST localhost:8081/api/rules -H 'Content-Type: application/json' \
  -d '{"username":"alice","symbol":"AAPL","condition":"PRICE_BELOW","threshold":180}'
```

## Tests

```bash
./mvnw test
```

This runs every unit test (JUnit 5 + Mockito) and every Cucumber acceptance test.
**Docker must be running**, because the watchlist and notification tests start a real PostgreSQL with Testcontainers.
The tests never call Finnhub (the price client is mocked) and don't need RabbitMQ.

Each use case has one Cucumber feature file, in the service that owns it:

| Use case | Feature file |
|---|---|
| UC-1 Select acting user | `watchlist-service/src/test/resources/features/UC1_select_user.feature` |
| UC-2 Create a rule | `watchlist-service/src/test/resources/features/UC2_create_rule.feature` |
| UC-3 View rules and alerts | `watchlist-service/src/test/resources/features/UC3_view_rules_and_alerts.feature` |
| UC-4 Pause or resume a rule | `alert-evaluation-service/src/test/resources/features/UC4_pause_resume_rule.feature` |
| UC-5 Delete a rule | `watchlist-service/src/test/resources/features/UC5_delete_rule.feature` |
| UC-6 Fetch stock prices | `market-data-service/src/test/resources/features/UC6_fetch_stock_prices.feature` |
| UC-7 Evaluate a price | `alert-evaluation-service/src/test/resources/features/UC7_evaluate_price.feature` |
| UC-8 Dismiss an alert | `notification-service/src/test/resources/features/UC8_dismiss_alert.feature` |
| UC-9 Re-activate a rule | `alert-evaluation-service/src/test/resources/features/UC9_reactivate_rule.feature` |

UC-4 and UC-9 are in alert-evaluation-service because their scenarios check what happens to prices after
a pause or re-activation. That change reaches this service as a `rule.changed` event. Pausing and re-activating in
watchlist-service are covered by its unit and controller tests.

To run one service's tests: `./mvnw test -pl watchlist-service -am` (`-am` also builds `messaging-contracts`).

## Design patterns

Each pattern's main type has a `// PATTERN: <Name> — <reason>` comment.

| Pattern | Where |
|---|---|
| Adapter | `market-data-service`: `finnhub/FinnhubPriceClient` turns Finnhub's `/quote` JSON (`c`, `pc`, `t`) into a `PriceTick` |
| Decorator | `market-data-service`: `price/RetryingLoggingPriceClient` wraps any `PriceClient` with retrying and logging |
| Strategy | `alert-evaluation-service`: `condition/ConditionStrategy` with `PriceAboveCondition`, `PriceBelowCondition`, `PercentChangeCondition` |
| Factory | `alert-evaluation-service`: `condition/ConditionStrategyFactory` |
| Chain of Responsibility | `alert-evaluation-service`: `chain/EvaluationCheck` with `ValidPriceCheck` → `RuleActiveCheck` → `ConditionMetCheck` |
| Observer (Publish-Subscribe) | Publishers: `RuleEventPublisher` (watchlist), `PricePublisher` (market-data), `AlertPublisher` (alert-evaluation). Subscribers: the `*Listener` classes |
| Template Method | `messaging-contracts`: `BaseMessageListener` (receive → handle → log errors). The listeners in watchlist, alert-evaluation and notification extend it; market-data-service only publishes, so it has no listener |
| Repository | `RuleRepository` (watchlist), `AlertRepository` (notification) |

## Project layout

```
pom.xml                      Maven parent (Java 25, Spring Boot 4.2, Cucumber)
messaging-contracts/         Shared library: event records, exchange/routing-key constants,
                             BaseMessageListener, SharedMessagingConfig (exchange + JSON converter)
docker-compose.yml           RabbitMQ, two PostgreSQL databases, the four services
<service>/Dockerfile         Two-stage build: Maven build, then a JRE 25 runtime
<service>/src/main/java/com/rv/stockalerts/<watchlist|marketdata|evaluation|notification>
                             (messaging-contracts uses com.rv.stockalerts.messaging)
<service>/src/test/...       Unit tests, acceptance/ (Cucumber steps), resources/features/
docs/                        Context, requirements, use cases, architecture, design patterns
```

## Troubleshooting

- **No alerts appear.** Check `docker compose logs market-data-service`. A `401` means the API key is missing or wrong.
  When the market is closed, prices don't change.
- **`./mvnw test` fails with "Could not find a valid Docker environment".** Start Docker.
- **A port is already in use.** Stop whatever uses ports 8081–8084, 5672 or 15672.
