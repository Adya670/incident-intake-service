# AI Usage

## Tools Used

- Codex / GPT-based coding assistant for requirement breakdown, API design iteration, code generation, test case generation, and documentation drafting.
- Local terminal and Maven test runs for verification.

## Where AI Helped

- Breaking the assignment into small spec-driven stages and commit boundaries.
- Drafting the initial Spring Boot structure, DTOs, controller/service scaffolding, and repository queries.
- Suggesting edge cases around idempotency, validation, retrieval, and lifecycle history.
- Accelerating README and submission-oriented documentation.

## Where AI Did Not Help Enough

- The final behavior choices still required manual judgment, especially:
  - treating `externalReferenceId` as an idempotency key
  - deciding what should be included in the machine-readable error contract
  - choosing the smallest useful history model
- Test isolation issues around incident history cleanup had to be debugged from actual failures and fixed manually.

## Example Workflow

Example prompt themes used during implementation:

- "Break this assignment into spec-driven backend stages with one commit per stage."
- "Design the externalReferenceId duplicate behavior for an incident intake API."
- "Suggest tests for a Spring Boot POST endpoint with validation and idempotent retry behavior."
- "Review whether the current API shape satisfies the assignment’s caller experience requirements."

## What Was Changed Or Rejected From AI Output

- Rejected returning `409 Conflict` for duplicate `externalReferenceId`; replaced it with idempotent `200 OK` returning the existing incident.
- Rejected overbuilding the lifecycle model into a strict workflow engine; kept a focused `CREATED` / `STATUS_CHANGED` history model.
- Rejected leaving architecture diagrams too abstract; updated diagrams to better match the actual Spring layers and behavior.
- Tightened tests and cleanup logic after observing real database constraint failures during execution.

## How The Result Was Verified

- Ran `./mvnw test` after each significant stage.
- Verified:
  - incident creation
  - validation failures
  - malformed requests
  - idempotent duplicate handling
  - retrieval by ID
  - list filtering
  - status updates
  - incident history retrieval
- Reviewed commit history to ensure each stage remained coherent and explainable.

## What I Would Do Differently For Production

- Add pagination and sorting for list endpoints.
- Add authentication, authorization, and requester identity propagation.
- Add database migrations with Flyway or Liquibase.
- Emit JSON logs with request correlation IDs.
- Add metrics and tracing.
- Add more explicit lifecycle transition rules if the business domain requires them.
- Add OpenAPI documentation and stronger contract tests.
