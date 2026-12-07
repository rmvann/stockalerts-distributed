# Prompts

## Initial Generation

**Prompt:**
> Read AGENTS.md and all files in docs/. Then, build the full system described there: the Maven parent project with the four services, Dockerfiles, docker-compose.yml (services, RabbitMQ, PostgreSQL databases), the design patterns in docs/05-design-patterns.md, unit tests, Cucumber acceptance tests for UC-1 to UC-9, and a README with setup and running instructions.
Before writing any code, show me your plan. Wait for my approval before building.
When building, finish by running ./mvnw test and fixing any failures.

## Refactoring

**Prompt:**
> 