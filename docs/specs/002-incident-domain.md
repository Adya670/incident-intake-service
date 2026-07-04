# 002 Incident Domain Model

## Goal

Define the initial incident persistence model that later API stages will use for intake, retrieval, filtering, lifecycle changes, and history tracking.

## Domain Model

### Incident

An incident represents a report that something went wrong in the field.

Fields:

- `id`: internal UUID assigned by the service.
- `title`: required short summary of the incident.
- `description`: optional additional context.
- `severity`: required enum, one of `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.
- `status`: required enum, initially `REPORTED`.
- `reportedBy`: required caller or person reporting the incident.
- `externalReferenceId`: optional caller-supplied reference. Uniqueness and duplicate handling are specified in a later idempotency stage.
- `createdAt`: timestamp set when the incident is first persisted.
- `updatedAt`: timestamp set when the incident is created or changed.

### Severity

Allowed values:

- `LOW`
- `MEDIUM`
- `HIGH`
- `CRITICAL`

### IncidentStatus

Initial lifecycle values:

- `REPORTED`
- `TRIAGED`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`

## Decisions

- Use UUIDs for internal incident IDs to avoid exposing sequential identifiers.
- Store enums as strings so database values remain readable and stable if enum ordering changes.
- Model `externalReferenceId` as nullable and unique at the database level. The graceful duplicate behavior will be implemented in the service layer in a later stage.
- Keep history/audit events out of this stage. Stage 2 only creates the core incident aggregate.
- Use JPA lifecycle callbacks for timestamps instead of requiring callers or services to supply them.

## Acceptance Criteria

- Incidents can be persisted and loaded through Spring Data JPA.
- New incidents default to `REPORTED`.
- `createdAt` and `updatedAt` are populated on first save.
- `externalReferenceId` can be queried when supplied.
- Severity and status are persisted as strings.

## Tests

- Persist and reload a valid incident.
- Verify default status and timestamps are set.
- Find an incident by external reference ID.
