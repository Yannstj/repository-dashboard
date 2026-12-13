# repository-dashboard

REST API for a personal planner / life tracker: habits, daily check-in, planner, journal, goals, workouts, meals, recipes, books, TV/movies and travel plans. Companion front end: [app-dashboard](https://github.com/Yannstj/app-dashboard).

## Stack

- Java 21, Spring Boot 4.1
- PostgreSQL 17, Flyway (migrations in `src/main/resources/db/migration`, never edited once committed)
- springdoc-openapi (Swagger UI)
- Tests: Karate 1.4 (integration tests against the real API) + ArchUnit, Testcontainers, JaCoCo (≥ 80 %)
- Docker / Docker Compose, GitHub Actions + SonarQube Cloud

## Hexagonal architecture

```
com.coloredsekai.dashboard
├── domain/            pure model (records, enums), no dependencies
├── application/       use cases: port/in, port/out, service, exception (no Spring)
└── infrastructure/
    ├── in/web/        controllers, requests, responses (Swagger annotations)
    ├── out/persistence/  JdbcClient repositories
    └── config/        use case wiring (UseCaseConfig)
```

Dependency rules are enforced by ArchUnit (`ArchitectureTest`).

## Prerequisites

- Java 21 and Maven (to run outside Docker)
- Docker (OrbStack or Docker Desktop)

## Configuration

Create a `.env` file at the root (ignored by git):

```properties
DB_URL=jdbc:postgresql://localhost:5433/dashboard
DB_USER=dashboard
DB_PASSWORD=change-me
CORS_ALLOWED_ORIGINS=http://localhost:5173
COMPOSE_DB_USER=dashboard
COMPOSE_DB_PASSWORD=change-me
```

`COMPOSE_DB_*` are used by `compose.yaml`; `DB_*` and `CORS_ALLOWED_ORIGINS` by the application.

## Run

Everything in Docker (database + API on port 8080):

```bash
docker compose up --build -d
```

Or only the database in Docker and the API locally:

```bash
docker compose up -d db
mvn spring-boot:run
```

The database is exposed on `127.0.0.1:5433`. Flyway applies the migrations at startup.

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI spec: http://localhost:8080/v3/api-docs

## Tests

```bash
mvn clean verify -Dorg.slf4j.simpleLogger.defaultLogLevel=error
```

- The tests start the application on a random port with a Testcontainers Postgres, so Docker must be running. With OrbStack: `export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock`.
- Karate scenarios live in `src/test/resources/karate`, one folder per resource, all run by `KarateTest`.
- Coverage report: `target/site/jacoco/index.html`.

## CI

`.github/workflows/ci.yml`: `mvn verify`, then SonarQube Cloud analysis (`SONAR_TOKEN` secret).
