# Incident Intake Service

Spring Boot backend work sample for an incident intake layer. The service will allow callers to report, retrieve, filter, and track the lifecycle of field incidents.

This repository is being built in small spec-driven stages. Each stage includes the relevant spec and implementation in the same commit so the design history remains reviewable.

## Service Context

![Incident Intake Service context diagram](docs/diagrams/service-context.svg)

## Current Stage

Stage 7 adds lifecycle status updates and persistent incident history.

![External reference idempotency sequence diagram](docs/diagrams/external-reference-idempotency.svg)

- Spec: [docs/specs/001-service-scope.md](docs/specs/001-service-scope.md)
- Spec: [docs/specs/002-incident-domain.md](docs/specs/002-incident-domain.md)
- Spec: [docs/specs/003-create-incident.md](docs/specs/003-create-incident.md)
- Spec: [docs/specs/004-error-contract.md](docs/specs/004-error-contract.md)
- Spec: [docs/specs/005-external-reference-idempotency.md](docs/specs/005-external-reference-idempotency.md)
- Spec: [docs/specs/006-retrieve-and-filter.md](docs/specs/006-retrieve-and-filter.md)
- Spec: [docs/specs/007-lifecycle-and-history.md](docs/specs/007-lifecycle-and-history.md)
- Structured application logging will be added in a later stage.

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
