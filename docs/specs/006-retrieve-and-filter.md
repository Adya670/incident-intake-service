# 006 Retrieve And Filter Incidents

## Goal

Add read-side endpoints so callers can fetch a single incident by internal ID and list incidents with a filter.

## API Contract

### GET /incidents/{id}

- Returns `200 OK` with the incident when the internal ID exists.
- Returns `404 Not Found` with the standard error contract when the internal ID does not exist.

### GET /incidents

- Returns `200 OK` with a JSON array of incidents.
- Supports optional filtering by `severity`.

Examples:

```text
GET /incidents
GET /incidents?severity=HIGH
```

## Decisions

- Use the internal UUID as the lookup key for the single-incident endpoint.
- Support `severity` as the first filter because it is already part of the core domain and is useful for triage workflows.
- Keep the list response as a flat array for now. Pagination is out of scope for this assignment.
- Reuse the Stage 4 error contract for not-found responses and invalid query or path values.

## Acceptance Criteria

- Existing incidents can be retrieved by internal ID.
- Unknown IDs return `404 Not Found` with the standard error contract.
- Listing without a filter returns all incidents.
- Listing with `severity` returns only matching incidents.

## Tests

- Retrieve an existing incident by ID.
- Return `404` for an unknown ID.
- List all incidents.
- Filter incidents by severity.
