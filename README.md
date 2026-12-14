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
├── domain/<theme>/              pure model (records, enums), no dependencies
├── application/                 use cases, no Spring
│   ├── port/in/                 use case interfaces (flat)
│   ├── port/out/                repository interfaces (flat)
│   ├── service/<theme>/         use case implementations
│   └── exception/               application exceptions (flat)
└── infrastructure/
    ├── in/web/<theme>/          controllers, requests, responses (Swagger annotations)
    ├── out/persistence/<theme>/ JdbcClient repositories
    ├── config/                  use case wiring (UseCaseConfig), CORS, security config
    └── security/                CurrentUser, unauthorized entry point
```

Themes (used by `domain`, `service`, `in/web` and `out/persistence`): `habit`, `planner`, `journal`, `goal`, `workout`, `food`, `media`, `travel`, `stats`, and `shared` (cross-cutting: `ImageUrls` in the domain, `ApiExceptionHandler` and `CreatedResponse` in `in/web`).

Naming rule: every file of an entity `X` carries its name: `XUseCase` (port in), `XService`, `XController`, `XRepository` (port out), `JdbcXRepository` (adapter), `CreateXRequest` / `XRequest`, `XResponse`. One use case, one service and one controller per entity (e.g. `HabitUseCase` offers `create`, `listActive`, `rename`, `archive`, `delete`).

Dependency rules are enforced by ArchUnit (`ArchitectureTest`).

## Prerequisites

- Java 21 and Maven (to run outside Docker)
- Docker (OrbStack or Docker Desktop)

## Configuration

Create a `.env` file at the root (ignored by git):

```properties
DB_URL=jdbc:postgresql://localhost:15433/dashboard
DB_USER=dashboard
DB_PASSWORD=change-me
CORS_ALLOWED_ORIGINS=http://localhost:15173,http://localhost:5173
COMPOSE_DB_USER=dashboard
COMPOSE_DB_PASSWORD=change-me
```

`COMPOSE_DB_*` are used by `compose.yaml`; `DB_*` and `CORS_ALLOWED_ORIGINS` by the application.

## Run

Everything in Docker (database, API, Keycloak, Mailpit and the front end, built from `../app-dashboard`):

```bash
docker compose up --build -d
```

Host ports are deliberately uncommon and bound to `127.0.0.1`, so they do not clash with other projects: front 15173, API 18080, Keycloak 18081, Mailpit 18025, Postgres 15433. Every service has `restart: always`: with OrbStack (or Docker) set to start at login, the whole stack comes back on its own after a reboot.

Or only the database in Docker and the API locally:

```bash
docker compose up -d db
mvn spring-boot:run
```

The database is exposed on `127.0.0.1:15433`. Flyway applies the migrations at startup.

- Swagger UI: http://localhost:18080/swagger-ui.html
- OpenAPI spec: http://localhost:18080/v3/api-docs

## Authentication (Keycloak)

Accounts are handled by Keycloak: the API and the front never see a password.

Authentication can be switched off for local use with `AUTH_ENABLED=false` in `.env` (without it, authentication stays on). The API is then open, every row belongs to one fixed user (`00000000-0000-0000-0000-000000000001`), and Keycloak and Mailpit are not started. The front reads the same switch (`VITE_AUTH_ENABLED`, set by the compose build). Never use it on a deployed API.

To turn authentication on, set `AUTH_ENABLED=true`, `COMPOSE_PROFILES=auth` and `KEYCLOAK_ISSUER_URI` in `.env`, then rebuild (`docker compose up --build -d`). Data created while it was off belongs to the fixed user: reassign it with an `UPDATE ... SET user_id` on each table, before the real account creates any data (some tables have per-user unique keys, a clash would make the update fail).

```bash
docker compose --profile auth up -d db keycloak mailpit
```

- Variables required in `.env`: `KEYCLOAK_ADMIN`, `KEYCLOAK_ADMIN_PASSWORD` (compose fails if missing). Keycloak reuses `COMPOSE_DB_USER` / `COMPOSE_DB_PASSWORD` for its own `keycloak` database.
- Keycloak admin console: http://localhost:18081 (bound to `127.0.0.1`). Runs in `start-dev` mode: local development only.
- Mailpit (captures all e-mails, nothing is sent out): http://localhost:18025, SMTP `mailpit:1025` inside the compose network.
- Issuer URL: `http://localhost:18081/realms/dashboard` (discovery: `/.well-known/openid-configuration`).
- Realm `dashboard` is imported from `keycloak/realm-dashboard.json` (no user, no secret). Public client `dashboard-front`: Authorization Code + PKCE (S256) only, redirect `http://localhost:15173/*` (compose front) and `http://localhost:5173/*` (dev server).
- Login theme: `keycloak/themes/dashboard/login` (CSS only, extends `keycloak.v2`).

Create an account locally: open the registration page of the front (or `/realms/dashboard/protocol/openid-connect/registrations?...` with a PKCE challenge), register with an e-mail and a password of at least 12 characters, then open the verification e-mail in Mailpit and click the link.

The realm is imported only when it does not exist yet, and the `keycloak` database is created by `keycloak/db-init` only on a fresh Postgres volume. To re-import the realm or replay the init script, reset everything (this erases all local data, including the application database):

```bash
docker compose down -v
docker compose up -d db keycloak mailpit
```

If the Postgres volume already exists and you only need the database, run `docker compose exec db psql -U "$COMPOSE_DB_USER" -d repository_dashboard -c "CREATE DATABASE keycloak"` once.

## Tests

```bash
mvn clean verify -Dorg.slf4j.simpleLogger.defaultLogLevel=error
```

- The tests start the application on a random port with a Testcontainers Postgres, so Docker must be running. With OrbStack: `export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock`.
- Karate scenarios live in `src/test/resources/karate`, one folder per resource, all run by `KarateTest`.
- Coverage report: `target/site/jacoco/index.html`.

## CI

`.github/workflows/ci.yml`: `mvn verify`, then SonarQube Cloud analysis (`SONAR_TOKEN` secret).
