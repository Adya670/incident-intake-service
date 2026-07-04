# Incident Intake Service

Spring Boot backend work sample for an incident intake layer. The service will allow callers to report, retrieve, filter, and track the lifecycle of field incidents.

This repository is being built in small spec-driven stages. Each stage includes the relevant spec and implementation in the same commit so the design history remains reviewable.

## Service Context

![Incident Intake Service context diagram](docs/diagrams/service-context.svg)

## Current Stage

Stage 3 adds the first API endpoint for incident intake.

- Spec: [docs/specs/001-service-scope.md](docs/specs/001-service-scope.md)
- Spec: [docs/specs/002-incident-domain.md](docs/specs/002-incident-domain.md)
- Spec: [docs/specs/003-create-incident.md](docs/specs/003-create-incident.md)
- Error contract and retrieval endpoints will be added in later stages.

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
