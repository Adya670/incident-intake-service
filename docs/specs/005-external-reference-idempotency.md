# 005 External Reference Idempotency

## Goal

Handle duplicate submissions with the same caller-supplied `externalReferenceId` gracefully.

## Decision

When `externalReferenceId` is present:

- if no incident exists with that value, create a new incident and return `201 Created`
- if an incident already exists with that value, return the existing incident with `200 OK`

This treats `externalReferenceId` as an idempotency key for caller retries.

## Rationale

- Intake systems are commonly retried after timeouts or network failures.
- Returning the existing incident is less disruptive for callers than surfacing a database uniqueness error.
- The caller still receives a complete incident resource, including the internal ID assigned by the service.

## Sequence

![External reference idempotency sequence diagram](../diagrams/external-reference-idempotency.svg)

## Acceptance Criteria

- The first request with a new `externalReferenceId` creates an incident.
- A repeated request with the same `externalReferenceId` does not create another incident.
- The duplicate request returns the existing incident with `200 OK`.
- Requests without `externalReferenceId` continue to create new incidents.

## Tests

- Create an incident with a new external reference ID.
- Repeat the same request and verify only one incident exists.
- Verify the duplicate request returns `200 OK`.
