# FinCore Transaction Service

A **portfolio-only** Java 25 / Spring Boot financial-transaction simulation with PostgreSQL and a synthetic TCP financial-institution endpoint. It is not a real payment gateway and contains no genuine financial-institution specifications or commercial iGATE code.

## Implementation history

1. `chore`: Spring Boot application entry point, project identity and ignore rules.
2. `build`: Gradle/Spring Boot 3.5.16, JPA, QueryDSL, validation, JDBC, PostgreSQL, JUnit.
3. `infra`: Docker Compose with PostgreSQL 17 and persistent volume.
4. `config`: dev/stg/prod YAML profiles (same configuration keys, environment-specific security policies).
5–13. `feat`/`test`: entity + DTO, repository + QueryDSL, mapper, TCP framing + mock, TCP client, transactional idempotency, service, controller, and API tests/docs.

## Local run (STS)

Requires **JDK 25**, **Gradle 9.1+**, Docker Desktop (WSL2 enabled), STS.

```bash
docker compose up -d
# If Gradle is installed: gradle bootRun
```

For STS, import **Existing Gradle Project** and choose a compatible installed Gradle distribution; this package does not include Gradle Wrapper binaries. Choose JDK 25 for the Gradle runtime. Default profile is `dev` (Spring Boot on port 8080, local mock institution on 19090, PostgreSQL on 5432).

Database dev defaults are **example-only**. For non-local deployment set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and use an external institution endpoint; stg/prod have mock mode disabled and Hibernate schema `validate`. Do not copy local credentials into a real environment. Compose environment variables (`POSTGRES_*`) configure the DB container independently from Spring `DB_*` variables.

## REST use

```http
POST http://localhost:8080/api/v1/payments
Idempotency-Key: demo-order-001
Content-Type: application/json

{"orderId":"ORDER-001","amount":12000.00}
```

Also see `docs/API_EXAMPLES.http` for GET, cancel, reconcile and timeout examples.

## Architecture

`controller -> service -> repository -> PostgreSQL`, with DTO/mapper boundaries and `integration` for a synthetic 4-byte length-prefixed TCP request/reply protocol. `config/QueryDslConfig.java` supplies QueryDSL factory.

## Resilience scenarios

- Repeated identical `Idempotency-Key` + payload returns the existing payment; a different payload with the same key results in HTTP 409.
- PostgreSQL advisory transaction lock and a unique constraint protect competing idempotency claims **within PostgreSQL**. They do not guarantee exactly-once execution at an external system.
- A TCP timeout is `UNKNOWN`, not `DECLINED`. The reconcile endpoint issues a **QUERY only**, never a new approval.
- A fair semaphore limits TCP requests to one concurrent slot **per application instance**.
- Mock institution uses in-memory ledger; an application restart clears its ledger.
- Cancellation changes local demo state only; it does **not** send an external reversal.

## Demo scenarios

Normal payment: `12000.00` -> `APPROVED`; simulated decline: `0.13` -> `DECLINED`; response delay: `999.99` -> `UNKNOWN`, then `POST /api/v1/payments/{id}/reconcile` -> `APPROVED`.

**Production gaps:** persistent reconciliation scheduler, durable outbox, real cancellation protocol, distributed session limits, observability, credential management, database migrations, authentication, broader tests. This is demonstration code rather than production-ready fintech infrastructure.

## Git history

The release bundle provides 13 ordered Git patches. Apply them to the existing repository with `git am` to preserve individual commit boundaries.
