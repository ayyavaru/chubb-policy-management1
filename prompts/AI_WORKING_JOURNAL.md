# AI working journal

Record actual AI-assisted work here during development. Do not claim prompts or decisions that were not made.

## Entry template
- Date:
- Task:
- Prompt or question:
- Suggested change:
- Accepted / modified / rejected:
- Reason and validation performed:

## Initial implementation notes
- Reviewed the supplied assessment screenshots and repository source.
- Identified Kafka integration as missing from the original project.
- Added a Spring Kafka producer and listener, a review/status event contract, a processed-event table with a unique event ID, and local KRaft Kafka in Docker Compose.
- Design choice: publish after the policy database transaction commits and use a database uniqueness constraint for consumer idempotency.
- Limitation to disclose: an outbox is recommended for production reliability; this implementation documents that trade-off rather than claiming atomic DB/Kafka delivery.
