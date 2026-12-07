# Architecture — Stock Alert System

## Architectural Style
Distributed, event-driven microservices.
The system is split into four Spring Boot services, each running in its own Docker container. Services that store data each have their own database.
Services communicate asynchronously through RabbitMQ events, and synchronously through REST only where an immediate answer is needed.

## Services
| Service | Responsibility |
|---|---|
| **Watchlist Service** | REST API for rules; serves the web page; owns the rules |
| **Market Data Service** | Fetches prices from Finnhub every 30 s for symbols with ACTIVE rules; publishes them |
| **Alert Evaluation Service** | Keeps an in-memory copy of rules; checks each price against them; triggers alerts |
| **Notification Service** | Stores and logs triggered alerts; REST API to list and dismiss them |

![Component diagram](uml-diagrams/component-image.png)

## Communication Flow

### Events (RabbitMQ)
| Event | Publisher | Consumers | Contents |
|---|---|---|---|
| `rule.changed` | Watchlist | Alert Evaluation | rule id, username, symbol, condition, threshold, status |
| `rule.deleted` | Watchlist | Alert Evaluation | rule id |
| `price.updated` | Market Data | Alert Evaluation | symbol, price, previous close, time |
| `alert.triggered` | Alert Evaluation | Notification, Watchlist | rule id, username, symbol, condition, threshold, price, time |

`alert.triggered` has two consumers: Notification stores the alert, and Watchlist marks the rule TRIGGERED.

### REST calls
| Caller | Called | Endpoint | Why REST |
|---|---|---|---|
| Browser | Watchlist | web page and `/api/rules` | User actions need an immediate response |
| Watchlist | Notification | `GET /api/alerts?username=` | The page needs the alerts to render |
| Market Data | Watchlist | `GET /api/rules/active-symbols` | Asks which symbols to fetch at the start of each round |
| Alert Evaluation | Watchlist | `GET /api/rules/active` | Loads all ACTIVE rules once at startup to rebuild its in-memory copy |
| Market Data | Finnhub | `GET /quote?symbol=` | Public API |

### Example: a price triggers an alert
1. Market Data asks Watchlist for active symbols, then requests each price from Finnhub.
2. Market Data publishes `price.updated` for AAPL.
3. Alert Evaluation checks its rules for AAPL: valid price → rule ACTIVE → condition met.
4. Alert Evaluation marks its copy of the rule TRIGGERED and publishes `alert.triggered`.
5. Notification stores the alert; Watchlist marks the rule TRIGGERED.
6. The page refreshes, and the alert appears.

## REST API
**Watchlist Service**
| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/rules` | Create a rule |
| `GET` | `/api/rules?username=` | List a user's rules |
| `PATCH` | `/api/rules/{id}/status` | Pause, resume or re-activate |
| `DELETE` | `/api/rules/{id}` | Delete a rule |
| `GET` | `/api/rules/active-symbols` | Symbols with at least one ACTIVE rule |
| `GET` | `/api/rules/active` | All ACTIVE rules (used by Alert Evaluation at startup) |

**Notification Service**
| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/alerts?username=` | List a user's alerts, newest first |
| `DELETE` | `/api/alerts/{id}` | Dismiss an alert |

## Data Ownership
| Service | Database | Owns |
|---|---|---|
| Watchlist | `watchlist-db` | Rules — the source of truth |
| Alert Evaluation | none (in memory) | A copy of ACTIVE rules: loaded from Watchlist at startup, then kept up to date by `rule.changed` and `rule.deleted` |
| Notification | `notification-db` | Alerts |
| Market Data | none | — |

No service reads another service's database.
Data is shared only through events and REST APIs.

## Why Distributed
- **Fault isolation:** if the Notification Service is down, alerts wait in RabbitMQ and are stored when it restarts; the rest of the system keeps working.
- **Independent scaling:** evaluation could run as several instances if the number of rules grew, without scaling the others.
- **Clear ownership:** each service owns one part of the data and one job, so it can change and be deployed on its own.
- **External API isolation:** only the Market Data Service talks to Finnhub, so rate limits and failures stay in one place.

**Trade-offs:**
- More moving parts to run and monitor.
- Rule data is duplicated (Watchlist and Alert Evaluation's in-memory copy), and the copy is updated a moment later (eventual consistency).
- Alert Evaluation needs Watchlist to be running when it starts, to load the rules.

## Deployment
All containers are defined in `docker-compose.yml` and start with `docker compose up --build`.

| Container | Port |
|---|---|
| watchlist-service (web page + API) | 8081 |
| market-data-service | 8082 |
| alert-evaluation-service | 8083 |
| notification-service | 8084 |
| rabbitmq (management UI) | 15672 |
| watchlist-db, notification-db (PostgreSQL) | internal |

The Finnhub API key is read from `.env` (`FINNHUB_API_KEY`).

![Deployment diagram](uml-diagrams/deployment-image.png)

## Key Design Decisions
| Decision | Why | Trade-off |
|---|---|---|
| RabbitMQ events between services | Senders don't wait; messages survive a service being down | Harder to follow than direct calls |
| Database per service (PostgreSQL) | Clear ownership; data survives container restarts | Rule data is duplicated |
| Alert Evaluation keeps an in-memory rule copy | No database needed; evaluation keeps working while Watchlist is down | The copy can lag slightly behind, and is reloaded from Watchlist on restart |
| Market Data asks Watchlist for active symbols each round | Simple and always correct; no extra state | No price fetching while Watchlist is down |
| Watchlist serves the Thymeleaf page | No JavaScript or cross-service browser calls | Watchlist depends on Notification for the alerts section |
| One-shot rules | No repeated alerts for the same condition | User must re-activate a rule to be alerted again |