# Chubb APAC Policy Management Platform

## Context
Operations users manage APAC insurance policies through an Angular dashboard. The dashboard calls a Spring Boot REST API. PostgreSQL stores policies and processed Kafka event IDs.

## Main request flow
1. Angular requests a filtered/paginated policy page.
2. Spring MVC validates query parameters and delegates to the application service.
3. Spring Data JPA executes a specification-backed query.
4. DTOs are returned as a page response.

## Event flow
1. A review flag or policy status update changes the policy in a database transaction.
2. The application publishes an in-process event.
3. A transactional event listener sends JSON to Kafka after commit.
4. A Kafka listener validates and records the event ID in `processed_policy_events`.
5. A unique constraint prevents duplicate event processing.

## Local components
- Angular: port 4200
- Spring Boot: port 8080
- PostgreSQL: port 5432
- Kafka (KRaft): port 9092
