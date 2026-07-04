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

## Curl Examples

Create a new incident:

```bash
curl -i -X POST http://localhost:8080/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Facility power outage",
    "description": "Backup generator failed during storm response",
    "severity": "HIGH",
    "reportedBy": "ops-dispatch",
    "externalReferenceId": "storm-123"
  }'
```

Retry the same incident with the same `externalReferenceId`:
The first call returns `201 Created`. The second returns `200 OK` with the existing incident.

```bash
curl -i -X POST http://localhost:8080/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Facility power outage",
    "description": "Backup generator failed during storm response",
    "severity": "HIGH",
    "reportedBy": "ops-dispatch",
    "externalReferenceId": "storm-123"
  }'
```

Create incidents without idempotency:
Each call creates a new incident because `externalReferenceId` is omitted.

```bash
curl -i -X POST http://localhost:8080/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Badge access alert",
    "severity": "MEDIUM",
    "reportedBy": "security-console"
  }'
```

Fetch one incident by internal ID:

```bash
curl -i http://localhost:8080/incidents/<incident-id>
```

List all incidents:

```bash
curl -i http://localhost:8080/incidents
```

Filter incidents by severity:

```bash
curl -i "http://localhost:8080/incidents?severity=HIGH"
```

Update incident status:

```bash
curl -i -X PATCH http://localhost:8080/incidents/<incident-id>/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS",
    "actor": "dispatcher-1",
    "message": "Assigned to response team"
  }'
```

Get incident history:

```bash
curl -i http://localhost:8080/incidents/<incident-id>/events
```

Validation failure example:

```bash
curl -i -X POST http://localhost:8080/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Missing required fields"
  }'
```

Invalid severity example:

```bash
curl -i -X POST http://localhost:8080/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Network outage",
    "severity": "URGENT",
    "reportedBy": "noc-operator"
  }'
```

Unknown incident ID example:

```bash
curl -i http://localhost:8080/incidents/11111111-1111-1111-1111-111111111111
```

Invalid query parameter example:

```bash
curl -i "http://localhost:8080/incidents?severity=URGENT"
```

Invalid UUID path example:

```bash
curl -i http://localhost:8080/incidents/not-a-uuid
```

## Notes For Review

- The commit history is intentionally stage-based so each design decision is reviewable.
- The project uses H2 for local execution and tests.
- AI usage details are documented in [AI_USAGE.md](AI_USAGE.md).
