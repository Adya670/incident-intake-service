# Incident Intake Service

Spring Boot backend work sample for an incident intake layer. The service will allow callers to report, retrieve, filter, and track the lifecycle of field incidents.

This repository is being built in small spec-driven stages. Each stage includes the relevant spec and implementation in the same commit so the design history remains reviewable.

## Service Context

![Incident Intake Service context diagram](docs/diagrams/service-context.svg)

## Current Stage

Stage 8 adds structured application logging and final submission documentation.

![External reference idempotency sequence diagram](docs/diagrams/external-reference-idempotency.svg)

- Spec: [docs/specs/001-service-scope.md](docs/specs/001-service-scope.md)
- Spec: [docs/specs/002-incident-domain.md](docs/specs/002-incident-domain.md)
- Spec: [docs/specs/003-create-incident.md](docs/specs/003-create-incident.md)
- Spec: [docs/specs/004-error-contract.md](docs/specs/004-error-contract.md)
- Spec: [docs/specs/005-external-reference-idempotency.md](docs/specs/005-external-reference-idempotency.md)
- Spec: [docs/specs/006-retrieve-and-filter.md](docs/specs/006-retrieve-and-filter.md)
- Spec: [docs/specs/007-lifecycle-and-history.md](docs/specs/007-lifecycle-and-history.md)
- Spec: [docs/specs/008-logging-and-documentation.md](docs/specs/008-logging-and-documentation.md)

## API Summary

- `POST /incidents`
  Creates a new incident. If `externalReferenceId` is supplied and already exists, returns the existing incident with `200 OK`.
- `GET /incidents/{id}`
  Retrieves one incident by internal UUID.
- `GET /incidents`
  Lists incidents. Supports optional `severity` filtering.
- `PATCH /incidents/{id}/status`
  Updates incident status and appends a history event.
- `GET /incidents/{id}/events`
  Returns the incident history timeline.

## Key Decisions

- Internal incident IDs are UUIDs.
- `externalReferenceId` acts as an idempotency key when provided.
- Errors use a consistent machine-readable JSON contract.
- History is stored as append-only incident events with `CREATED` and `STATUS_CHANGED` event types.
- Application logs use structured key-value messages for downstream parsing.

## Requirements

- Java 17
- Maven Wrapper included in this repository

## Run

```bash
./mvnw spring-boot:run
```

## Test

```bash
./mvnw test
```

## Notes For Review

- The commit history is intentionally stage-based so each design decision is reviewable.
- The project uses H2 for local execution and tests.
- AI usage details are documented in [AI_USAGE.md](AI_USAGE.md).
