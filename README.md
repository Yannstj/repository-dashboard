# repository-dashboard

API REST du planner / life tracker personnel (habitudes, check-in quotidien, planner, journal, objectifs, workouts, repas, recettes, livres, séries et films). Front associé : [app-dashboard](https://github.com/Yannstj/app-dashboard).

## Stack

- Java 21, Spring Boot 4.1
- PostgreSQL 17, Flyway (migrations dans `src/main/resources/db/migration`, jamais modifiées une fois commitées)
- springdoc-openapi (Swagger UI)
- Tests : Karate 1.4 (tests d'intégration sur l'API réelle) + ArchUnit, Testcontainers, JaCoCo (≥ 80 %)
- Docker / Docker Compose, GitHub Actions + SonarQube Cloud

## Architecture hexagonale

```
com.coloredsekai.dashboard
├── domain/            modèle pur (records, enums), aucune dépendance
├── application/       use cases : port/in, port/out, service, exception (sans Spring)
└── infrastructure/
    ├── in/web/        controllers, requests, responses (annotations Swagger)
    ├── out/persistence/  repositories JdbcClient
    └── config/        câblage des use cases (UseCaseConfig)
```

Les règles de dépendance sont vérifiées par ArchUnit (`ArchitectureTest`).

## Prérequis

- Java 21 et Maven (pour lancer hors Docker)
- Docker (OrbStack ou Docker Desktop)

## Configuration

Créer un fichier `.env` à la racine (ignoré par git) :

```properties
DB_URL=jdbc:postgresql://localhost:5433/dashboard
DB_USER=dashboard
DB_PASSWORD=change-me
CORS_ALLOWED_ORIGINS=http://localhost:5173
COMPOSE_DB_USER=dashboard
COMPOSE_DB_PASSWORD=change-me
```

`COMPOSE_DB_*` servent à `compose.yaml` ; `DB_*` et `CORS_ALLOWED_ORIGINS` à l'application.

## Lancer

Tout en Docker (base + API sur le port 8080) :

```bash
docker compose up --build -d
```

Ou la base seule en Docker et l'API en local :

```bash
docker compose up -d db
mvn spring-boot:run
```

La base est exposée sur `127.0.0.1:5433`. Flyway applique les migrations au démarrage.

- Swagger UI : http://localhost:8080/swagger-ui.html
- Spec OpenAPI : http://localhost:8080/v3/api-docs

## Tests

```bash
mvn clean verify -Dorg.slf4j.simpleLogger.defaultLogLevel=error
```

- Les tests démarrent l'application sur un port aléatoire avec un Postgres Testcontainers : Docker doit tourner. Avec OrbStack : `export DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock`.
- Les scénarios Karate sont dans `src/test/resources/karate`, un dossier par ressource, lancés par `KarateTest`.
- Rapport de couverture : `target/site/jacoco/index.html`.

## CI

`.github/workflows/ci.yml` : `mvn verify` puis analyse SonarQube Cloud (secret `SONAR_TOKEN`).
