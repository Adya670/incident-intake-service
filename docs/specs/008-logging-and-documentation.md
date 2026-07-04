# 008 Logging And Documentation

## Goal

Add structured application logs for the main workflows and complete the final submission documentation.

## Logging Scope

The service emits application logs for:

- incident created
- duplicate external reference returned
- incident retrieved
- incident list requested
- incident status changed
- incident history retrieved
- handled API errors

## Logging Format

Logs use a consistent key-value structure so downstream parsers can extract fields reliably.

Example:

```text
event=incident_created incidentId=... severity=HIGH status=REPORTED reportedBy=ops-dispatch externalReferenceId=storm-123
```

## Documentation Scope

- Update `README.md` with endpoint summary, key design decisions, run/test instructions, and submission notes.
- Add `AI_USAGE.md` describing tools used, prompts/workflow, verification, and production follow-ups.

## Acceptance Criteria

- Main service operations emit structured application logs.
- Error handling emits structured warning/error logs.
- `README.md` is sufficient for a reviewer to run and evaluate the project.
- `AI_USAGE.md` explains how AI was used and verified.
