# Design Patterns — Stock Alert System

| Pattern | Type | Requirements | Why it was used | Location |
|---|---|---|---|---|
| Adapter | Structural | FR-7 | Converts Finnhub's JSON (`c`, `pc`, `t`) into the system's own `PriceTick`, so the rest of the code never depends on Finnhub's format | _TBD_ (market-data-service) |
| Decorator | Structural | FR-7, NFR-6 | Wraps the Finnhub client to add retrying and logging around each call without changing the client itself | _TBD_ (market-data-service) |
| Strategy | Behavioral | FR-8, FR-12 | Each condition (price above, price below, percent change) is its own class with one `isMet` method; new conditions can be added without changing existing code | _TBD_ (alert-evaluation-service) |
| Factory | Creational | FR-4, FR-8 | Creates the correct condition strategy from a rule's condition type in one place | _TBD_ (alert-evaluation-service) |
| Chain of Responsibility | Behavioral | FR-11, FR-12, FR-13 | Each price update passes through ordered checks (valid price → rule active → condition met); any check can stop it, and new checks can be added as one class | _TBD_ (alert-evaluation-service) |
| Observer (Publish-Subscribe) | Behavioral | FR-15, NFR-3 | Services publish events to RabbitMQ without knowing who listens; `alert.triggered` is consumed by both Notification and Watchlist | _TBD_ (all services) |
| Template Method | Behavioral | NFR-3 | A base message listener defines the fixed steps for every RabbitMQ consumer (read message → handle → log errors); each listener fills in only its own handling step | _TBD_ (all services) |
| Repository | Data access | FR-2 – FR-6, FR-16 | Keeps database code out of business logic in the services that store data, and allows mocking in tests | _TBD_ (watchlist-service, notification-service) |