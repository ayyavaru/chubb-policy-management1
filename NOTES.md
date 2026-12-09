# Engineering notes

## Architecture
- Angular is a standalone SPA; Spring Boot exposes a versioned REST API.
- Backend dependencies flow API -> application service -> domain/repository abstractions.
- PostgreSQL is the system of record. Flyway owns schema changes; Hibernate validates the schema.
- Kafka carries integration events for policy review flags and policy status changes.
- Caffeine is a bounded, time-limited local cache for policy details and summary data.

## Kafka decisions
- Topic: `policy-review-events` (also carries `POLICY_STATUS_CHANGED` events).
- Kafka message key: policy UUID, keeping events for a policy partition-affine.
- Producer sends after the relational transaction commits.
- Consumer persists processed event IDs in PostgreSQL. A unique constraint is the final duplicate guard.
- Consumer database processing is transactional and offsets are acknowledged after listener success.
- Local Compose uses a single-node KRaft broker for developer convenience, not production availability.

## Trade-offs and production hardening
- This assessment implementation demonstrates after-commit publishing and idempotent consumption. A production deployment should use a transactional outbox to close the crash window between database commit and Kafka publish, plus monitored retry topics/dead-letter handling, schema evolution, authentication/TLS, and multi-broker replication.
- The consumer currently records the event as processed (audit/integration receipt). Additional downstream workflow actions can be added transactionally in the same service.
- Caffeine is process-local; use a distributed cache only if multi-instance cache coherence is required.
