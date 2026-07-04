# 003 Create Incident

## Goal

Allow callers to submit a new incident report through the intake API.

## API Contract

### Endpoint

`POST /incidents`

### Request

Required fields:

- `title`
- `severity`
- `reportedBy`

Optional fields:

- `description`
- `externalReferenceId`

Example:

```json
{
  "title": "Facility power outage",
  "description": "Backup generator failed during storm response",
  "severity": "HIGH",
  "reportedBy": "ops-dispatch",
  "externalReferenceId": "storm-123"
}
```

### Response

On success, return `201 Created` with the persisted incident.

Example:

```json
{
  "id": "0b61b7c7-7e88-4d72-b1d4-e8866d8baf28",
  "title": "Facility power outage",
  "description": "Backup generator failed during storm response",
  "severity": "HIGH",
  "status": "REPORTED",
  "reportedBy": "ops-dispatch",
  "externalReferenceId": "storm-123",
  "createdAt": "2026-07-04T15:30:00Z",
  "updatedAt": "2026-07-04T15:30:00Z"
}
```

## Decisions

- Keep the intake request focused on fields explicitly required by the assignment plus two pragmatic optional fields: `description` and `externalReferenceId`.
- The service, not the caller, assigns the internal ID, default status, and timestamps.
- Stage 3 uses Bean Validation for required request fields. A consistent machine-readable error contract will be introduced in Stage 4.
- Duplicate `externalReferenceId` handling is intentionally deferred to the later idempotency stage.

## Acceptance Criteria

- A valid request creates and persists a new incident.
- The response includes internal ID, default status, and timestamps.
- Missing required fields return `400 Bad Request`.
- The incident is persisted with `REPORTED` status.

## Tests

- Create an incident successfully.
- Reject a request with missing required fields.
