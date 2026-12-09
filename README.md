# Chubb APAC Policy Management Platform

Assessment implementation: Java 17, Spring Boot 3, PostgreSQL, Flyway, OpenAPI 3, Angular.

## Prerequisites
- JDK 17
- Maven 3.9+
- Docker Desktop
- Node.js 20+ and npm

## Start PostgreSQL
From the repository root:
```bash
docker compose up -d postgres kafka
```
The database is `chubb_policies`; local credentials are `chubb` / `chubb_local_password`. Kafka is available at `localhost:9092`.

## Run backend
```bash
cd backend
mvn spring-boot:run
```
Flyway creates the schema and inserts 200 synthetic APAC policies on first startup.

- API: http://localhost:8080/api/v1/policies
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API examples
```bash
curl 'http://localhost:8080/api/v1/policies?page=0&size=20&sortBy=policyNumber&sortDirection=asc'
curl 'http://localhost:8080/api/v1/policies?search=Pacific&status=ACTIVE'
curl 'http://localhost:8080/api/v1/policies/summary'
curl -X PATCH http://localhost:8080/api/v1/policies/flag -H 'Content-Type: application/json' -d '{"policyIds":["00000000-0000-0000-0000-000000000000"]}'
```

## Configuration
Override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERVER_PORT` through environment variables. Do not use the sample local password outside local development.

## Notes on assessment scope
The video identifies a 14-field policy schema, UUID identifiers, four endpoints, 200+ seeded records, p95 <300ms, caching, and optional Kafka. The 14 fields implemented here are documented by the entity and migration. Kafka event publishing/consumption, advanced performance verification, and the Angular dashboard are subsequent implementation stages.

## Run Angular dashboard
```bash
cd frontend
npm install
npm start
```
Open http://localhost:4200. The dashboard calls the backend at `http://localhost:8080`.

## Kafka event flow

The policy review workflow publishes a `POLICY_FLAGGED_FOR_REVIEW` event to the
`policy-review-events` topic after the policy database transaction commits.
The producer uses the policy UUID as the Kafka key. The consumer stores each
processed `eventId` in `processed_policy_events`; the unique database constraint
makes redelivered events idempotent. Consumer processing and the processed-event
insert share one database transaction. Kafka offsets are committed after the
listener returns successfully; malformed or failed messages are retried by the
listener/container according to Spring Kafka defaults.

Kafka code:
- `kafka/event/PolicyEvent.java`: event contract
- `kafka/producer/PolicyEventPublisher.java`: after-commit producer
- `kafka/consumer/PolicyEventConsumer.java`: listener and idempotency check
- `kafka/domain/ProcessedPolicyEvent.java`: persisted processing record
- `db/migration/V4__create_processed_policy_events.sql`: deduplication table

Run the complete stack:
```bash
docker compose up --build
```
Frontend: http://localhost:4200
Backend: http://localhost:8080
Swagger: http://localhost:8080/swagger-ui/index.html

For local non-Docker backend runs, start PostgreSQL and Kafka first, then use
`mvn spring-boot:run` from `backend`. The default Kafka bootstrap address is
`localhost:9092`; override it with `KAFKA_BOOTSTRAP_SERVERS`.

Status update example:
```bash
curl -X PATCH http://localhost:8080/api/v1/policies/<POLICY_UUID>/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"ACTIVE"}'
```
Both a newly applied review flag and a changed policy status produce a Kafka
event. Repeating a flag on an already-flagged policy does not emit another event.

## Frontend dependency lockfile note
The supplied frontend lockfile may be out of sync with package.json on some
npm versions. The frontend Docker build uses `npm install --no-audit --no-fund`
to reconcile dependencies during image creation. To restore a reproducible
clean-install workflow locally, run `npm install` inside `frontend` and commit
the regenerated `package-lock.json`; then `npm ci` can be used.
