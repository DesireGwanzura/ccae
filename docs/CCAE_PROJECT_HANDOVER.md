# CCAE project handover

## Purpose

CCAE is an AI-free candidate code assessment engine. It accepts opaque external
candidate and assignment references, coordinates source acquisition through
replaceable adapters, records technical evidence, performs deterministic
calculation, routes work for human review, and returns technical outcomes. It
does not own recruitment, candidates, hiring decisions, tenants, documents, or
production file storage.

## Current implementation status

This handover is maintained as implementation progresses. It is not a claim that
the complete system is finished.

Implemented and verified:

- JHipster/Spring Boot/JWT/Flyway/Angular foundation and existing user administration.
- Idempotent assessment submission intake at `POST /api/assessments/submissions`.
- Initial assessment and submission persistence migrations.
- Deterministic scoring core with decimal arithmetic, weighted priorities,
  exclusion of unassessed/infrastructure observations, and critical-gate output.
- Integration-test mail configuration and passing integration suite.
- Forward-only V4 persistence schema for attempts, executions, rubrics,
  observations, scoring revisions, evidence, reviews, outbox, audit, and
  integration calls.

Not yet implemented:

- JPA model and services for the V4 schema.
- Lifecycle/outbox processors, source/verification/execution adapters, mock
  fixtures, reporting, expanded secured APIs, CCAE Angular screens, and the
  complete local demonstration.

## Architecture direction

Core processing uses immutable records: an assessment has attempts; an attempt
has execution runs and observations; score calculations become append-only
scoring revisions; reviewer decisions and adjustments are separate append-only
records. Large artifacts are represented only by evidence references. Outbox
events are durable database records and are dispatched after transaction commit.

Scoring consumes recorded observations rather than executing code. Execution is
represented behind an adapter boundary and must remain outside the Spring Boot
process. Local execution simulation must be labelled as simulated.

## Local verification

Run the targeted scoring tests with:

`./gradlew test --tests org.enviro.ccae.service.ScoringEngineTest`

Run all integration tests with:

`./gradlew integrationTest`

The implementation checklist and current status are in
`docs/CCAE_IMPLEMENTATION_CHECKLIST.md` and `docs/PROJECT_STATUS.md`.

## Outstanding decisions

The active Java 21 build configuration is retained. The Java 25 requirement is
documented as a compatibility decision rather than silently applied. The current
P1–P5 mapping is 5–1 as specified in the assessment addendum; future rubric
storage will retain priorities/configuration per version for traceability.
