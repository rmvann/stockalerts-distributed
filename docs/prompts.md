# Prompts

## Initial Generation

**Prompt:**
> Read AGENTS.md and all files in docs/. Then, build the full system described there: the Maven parent project with the four services, Dockerfiles, docker-compose.yml (services, RabbitMQ, PostgreSQL databases), the design patterns in docs/05-design-patterns.md, unit tests, Cucumber acceptance tests for UC-1 to UC-9, and a README with setup and running instructions.
Before writing any code, show me your plan. Wait for my approval before building.
When building, finish by running ./mvnw test and fixing any failures.

## Refactoring

**Prompt:**
> Refactor only, behavior must not change and all tests must keep passing.
The message contracts are duplicated across services: all event records (AlertTriggeredEvent, RuleChangedEvent, RuleDeletedEvent, PriceUpdatedEvent) and BaseMessageListener. The exchange name and routing keys are also duplicated in every RabbitConfig, and the JSON converter setup. A field renamed in one copy will break the others.
Create a messaging-contracts module in the parent pom with the event records, the exchange and routing-key constants, BaseMessageListener and the shared converter config. Make all four services use it and delete the duplicates. Each service keeps its own queues and bindings.
Show me your plan before changing code.