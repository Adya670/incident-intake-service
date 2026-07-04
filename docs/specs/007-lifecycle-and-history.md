# 007 Lifecycle And Incident History

## Goal

Capture how an incident changes over time and expose that history through the API.

## API Contract

### PATCH /incidents/{id}/status

Request:

```json
{
  "status": "IN_PROGRESS",
  "actor": "dispatcher-1",
  "message": "Assigned to response team"
}
```

Behavior:

- Updates the incident status.
- Returns `200 OK` with the updated incident.
- Appends a history event recording the transition.

### GET /incidents/{id}/events

- Returns `200 OK` with the ordered event history for the incident.
- Returns `404 Not Found` when the incident does not exist.

## Event Model

Each event records:

- `eventType`
- `actor`
- `message`
- `createdAt`
- `fromStatus` when relevant
- `toStatus` when relevant

## Decisions

- Record a `CREATED` event when an incident is first accepted.
- Record a `STATUS_CHANGED` event for each lifecycle transition.
- Keep the status model open for repeated transitions; this stage does not impose a strict state machine.
- Store history separately from the incident row so the event timeline remains append-only.

## Acceptance Criteria

- New incidents create an initial history event.
- Status changes update the incident and append a history event.
- Event history can be retrieved in chronological order.
- Unknown incident IDs return the standard `404` error contract.

## Tests

- Change incident status successfully.
- Verify a status change creates a history event.
- Retrieve history for an incident and see both `CREATED` and `STATUS_CHANGED`.
- Return `404` for unknown incident IDs.
