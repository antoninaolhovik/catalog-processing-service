# Catalog File Processing Service

This is the reference implementation of a mentoring project. A Spring Boot service scans a folder for partner
catalog files (JSON or CSV), parses and validates them, saves the products to a database, and moves each file
to `processed/` or `failed/`.

- Task description: [docs/TASK.md](docs/TASK.md)

## Steps (branches)

Each step has its own branch. Every branch is built on the previous one, so `git diff step-02-model step-03-parser`
shows exactly what one step adds.

| Branch | Step | Main topics |
|---|---|---|
| [`step-01-environment`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-01-environment) | Environment & configuration | `@ConfigurationProperties`, `@PostConstruct`, Docker Compose PostgreSQL, Testcontainers |
| [`step-02-model`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-02-model) | Modeling & data mapping | records, JPA entities, Jackson JSON/CSV config, `@Qualifier` |
| [`step-03-parser`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-03-parser) | Parsing layer | Strategy, Resolver, `List<>` injection, `FileFormat` enum, header-based CSV |
| [`step-04-scanner`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-04-scanner) | File scanner & mover | `java.nio.file`, `DirectoryStream` + glob, `Files.move`, interfaces for DI |
| [`step-05-validation`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-05-validation) | Validation | Bean Validation, Composite + Strategy, `Clock` |
| [`step-06-1-schema`](https://github.com/antoninaolhovik/catalog-processing-service/tree/step-06-1-schema) | Step 6.1: DB schema | Flyway baseline + migrations, constraints, `ddl-auto: validate` |
| `step-06-2-import` | Step 6.2: Persistence | Spring Data JPA, upsert, `@Transactional` |
| `step-06-3-transactions` | Step 6.3: Transactions | `TransactionTemplate`, `REQUIRES_NEW`, import audit, commit and rollback tests |
| `step-07-concurrency` | Concurrent processing | `ExecutorService`, `CompletableFuture`, `@PreDestroy`, `REQUIRES_NEW`, move after commit |
| `step-08-scheduling` | Scheduling & logging | `@Scheduled`, Logback + MDC, sample files |
| `step-09-brands` | Schema change | expand/contract migration (`brands` table) |

Steps without a link are not written yet.

## Run

Requirements: Java 21 and Docker (Docker Desktop or another engine).

```bash
docker compose up -d        # PostgreSQL 16 on localhost:5432, wait until it is "healthy"
docker compose ps
./mvnw spring-boot:run      # drop files into data/input-folder
./mvnw test                 # starts its own PostgreSQL with Testcontainers
docker compose down         # stop the DB (add -v to also delete the data volume)
```

- `spring-boot-docker-compose` (dev only) also starts `docker-compose.yml` automatically on `spring-boot:run`,
  so the first command is optional. It is skipped in tests.
- DB settings come from env variables with local defaults: `DB_URL`, `DB_USER`, `DB_PASSWORD` (app) and
  `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_PORT` (compose). The defaults are `catalog` / `catalog` / `catalog`.
- The JVM runs with `-Duser.timezone=UTC` (set in `pom.xml`), because PostgreSQL rejects legacy zone names
  such as `Europe/Kiev`. If you run the app from the IDE, add the same VM option.

All steps use PostgreSQL (Docker locally, Testcontainers in tests).
