# CCAE goal and current status

## Goal

Deliver CCAE as a standalone, production-oriented technical-assessment engine:
it accepts external assessment submissions, acquires source through replaceable
adapters, records immutable verification/execution evidence, calculates
reproducible deterministic scores, routes assessments for human review, reports
results, and preserves audit/provenance. It must run locally with mock external
services and must not use AI to make assessment decisions.

## Current position — 20 November 2026

Completed:

- Preserved and validated the JHipster, JWT, user administration, PostgreSQL,
  Flyway, and Angular foundations.
- Stabilised the assessment intake test path and shared integration-test mail
  configuration. `./gradlew integrationTest` passes.
- Documented the implementation plan and the binding assessment/scoring rules.
- Began the deterministic scoring module: priority weighting, decimal arithmetic,
  exclusion of unassessed/infrastructure observations, and separate critical-gate
  reporting are implemented with unit tests.

In progress:

- Persisting rubric versions, immutable execution observations, scoring
  revisions, evidence packets, review records, and outbox events.

Not yet implemented:

- Source acquisition, verification, isolated execution, mock integrations,
  lifecycle orchestration, reports, audit/integration monitoring, CCAE Angular
  feature screens, role-specific endpoints, fixture reset, and the full
  demonstration workflow.

## Immediate next delivery

Create the forward-only Flyway migration and persistence model for assessment
attempts, execution runs, versioned rubrics, observations, scoring revisions,
evidence references, and audit/outbox records. Then expose the scoring workflow
through secured REST APIs and build the corresponding Angular screens.
