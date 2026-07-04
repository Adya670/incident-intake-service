# 001 Service Scope

## Goal

Create the foundation for a Spring Boot incident intake service used by callers to report and track field incidents.

## Responsibilities

- Accept new incident reports.
- Retrieve incident records.
- Support filtering for incident lists.
- Track lifecycle changes.
- Preserve enough history to explain what happened and when.
- Return consistent machine-readable errors.
- Emit structured logs useful for production debugging.

## Non-Goals

- Authentication and authorization.
- Multi-tenant access control.
- External notification delivery.
- Production database configuration.
- Distributed tracing infrastructure.
- Advanced workflow automation.

## Service Context

```mermaid
flowchart LR
    Caller[Incident Reporter or External System] -->|HTTP JSON| API[Incident Intake Service]
    API --> DB[(H2 Database)]
    API --> Logs[Structured Logs]
```

## Technical Decisions

- Java 17 with Spring Boot.
- Spring Web for REST endpoints.
- Spring Validation for request validation.
- Spring Data JPA for persistence.
- H2 for local and test persistence.
- JUnit and Spring Boot Test for integration-style verification.
- UUIDs for internal incident identifiers in later stages.

## Acceptance Criteria

- Project builds successfully.
- Application context loads.
- README includes initial run and test commands.
- Later stages add domain behavior incrementally.
