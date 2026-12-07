# Build context is the repository root (see docker-compose.yml), because the parent pom is needed.

# ---- Build stage ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Copy the build files first so dependencies are cached until a pom changes
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY messaging-contracts/pom.xml messaging-contracts/
COPY watchlist-service/pom.xml watchlist-service/
COPY market-data-service/pom.xml market-data-service/
COPY alert-evaluation-service/pom.xml alert-evaluation-service/
COPY notification-service/pom.xml notification-service/
RUN ./mvnw -B -q -pl alert-evaluation-service -am dependency:go-offline

COPY messaging-contracts/src messaging-contracts/src
COPY alert-evaluation-service/src alert-evaluation-service/src
# Tests run with ./mvnw test on the host (some need Docker themselves)
RUN ./mvnw -B -q -pl alert-evaluation-service -am package -DskipTests

# ---- Run stage ----
FROM eclipse-temurin:25-jre
# curl is used by the Docker Compose healthcheck
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN useradd --system --create-home app
USER app
WORKDIR /app
COPY --from=build /workspace/alert-evaluation-service/target/app.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
