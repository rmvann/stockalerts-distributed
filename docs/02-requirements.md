# Requirements — Stock Alert System

## Functional Requirements
| ID | Requirement |
|---|---|
| FR-1 | The system shall allow a user to select a username from an account list to act as this user. |
| FR-2 | The system shall display a list of a user's ACTIVE rules. |
| FR-3 | The system shall display a list of a user's TRIGGERED rules. |
| FR-4 | The system shall allow a user to create a new ACTIVE rule. |
| FR-5 | The system shall allow a user to delete an active rule. |
| FR-6 | The system shall allow a user to PAUSE an active rule, keeping in the active list but suspending alerts. |
| FR-7 | The system shall perform Finnhub API calls to get updated stock prices on ACTIVE rules every 30 seconds. |
| FR-8 | The system shall require each rule to have a stock symbol, a condition (price above, price below, or percent change from the previous close) and a threshold. |
| FR-9 | The system shall reject a rule with an empty symbol, a missing condition, or a threshold less than or equal to 0. |
| FR-10 | The system shall allow a user to resume a PAUSED rule. |
| FR-11 | The system shall ignore price updates with a missing or zero price. |
| FR-12 | The system shall evaluate each valid price update against the ACTIVE rules for that symbol. |
| FR-13 | When a rule's condition is met, the system shall create an alert and mark the rule as TRIGGERED, so it fires only once. |
| FR-14 | An alert shall show the symbol, condition, threshold, the price that triggered it, and the time. |
| FR-15 | When a rule is created, paused, resumed or deleted, the system shall update the services that fetch prices and evaluate rules. |
| FR-16 | The system shall allow a user to dismiss an alert, removing it from their alert list. |
| FR-17 | The system shall allow a user to re-activate a TRIGGERED rule, setting it back to ACTIVE. |

## Non-Functional Requirements
| ID | Requirement |
|---|---|
| NFR-1 | The system shall run with one command. |
| NFR-2 | No service shall access another service's database. |
| NFR-3 | Services shall communicate through RabbitMQ. |
| NFR-4 | The Finnhub API key shall be read from an environment variable and never stored in the source code. |
| NFR-5 | The web page shall still display a user's rules when the Notification Service is unavailable. |
| NFR-6 | The system shall stay within Finnhub's free-tier limit of 60 API calls per minute. |
| NFR-7 | All unit and acceptance tests shall run with `./mvnw test`. |