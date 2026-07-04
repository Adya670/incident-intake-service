# 004 Error Contract

## Goal

Return a consistent, machine-readable error payload for failure cases exposed by the current API.

## Error Shape

All handled errors return JSON with this structure:

```json
{
  "timestamp": "2026-07-04T15:30:00Z",
  "status": 400,
  "error": "VALIDATION_FAILED",
  "message": "Request validation failed",
  "path": "/incidents",
  "details": [
    {
      "field": "title",
      "message": "must not be blank"
    }
  ]
}
```

Fields:

- `timestamp`: server-side UTC timestamp for the error response
- `status`: HTTP status code
- `error`: stable machine-readable error code
- `message`: human-readable summary
- `path`: request path
- `details`: optional list of field-level validation issues

## Decisions

- Use a single global exception handler so the contract stays consistent as new endpoints are added.
- Distinguish validation failures from malformed JSON and unsupported enum values:
  - `VALIDATION_FAILED` for Bean Validation errors
  - `MALFORMED_REQUEST` for invalid JSON payloads or unreadable request bodies
  - `NOT_FOUND` reserved for later retrieval endpoints
  - `INTERNAL_ERROR` for unexpected failures
- Keep the field-level `details` array only when the failure is tied to specific request fields.

## Acceptance Criteria

- Missing required request fields return the structured error payload.
- Malformed request bodies return the structured error payload.
- Invalid enum values return the structured error payload.
- The current success response for `POST /incidents` remains unchanged.

## Tests

- Return field-level validation errors for missing required fields.
- Return a malformed request error for invalid JSON.
- Return a malformed request error for an unsupported severity value.
