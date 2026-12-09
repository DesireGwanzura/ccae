# CCAE implementation checklist

This checklist is the execution record for the complete-delivery handover. A
checked item requires implemented code and proportionate verification; a design
document or placeholder does not qualify.

## Foundation

- [x] Inspect repository, migrations, architecture tests, working tree, plan, and scoring specification.
- [x] Preserve existing JHipster/JWT/user-management foundation and Flyway configuration.
- [x] Stabilise shared integration-test mail configuration and intake suite.
- [x] Document Java 21 versus Java 25 as an explicit compatibility decision.
- [ ] Run and record final clean backend, integration, Angular, and production-build validation.

## Persistence and lifecycle

- [x] Initial assessment/submission migration and idempotent intake are present.
- [ ] Add forward-only migrations for attempts, execution runs, rubrics, observations, scoring revisions, evidence, review, outbox, audit, and integration calls.
- [ ] Implement entities, repositories, optimistic locking, constraints, indexes, and persistence tests.
- [ ] Implement validated lifecycle transitions, durable work records, retry classification, and restart recovery.

## Processing and integrations

- [ ] Implement source, Document Service, consumer, execution, notification, and messaging ports.
- [ ] Implement realistic mock adapters, fixtures, scenarios, logs, and local configuration.
- [ ] Implement acquisition, verification, isolated-execution simulation, immutable observations, and findings.
- [ ] Implement outbox dispatcher and integration monitoring.

## Scoring, evidence, review, and reports

- [x] Implement initial deterministic weighted scoring core with decimal arithmetic and critical-gate reporting.
- [ ] Persist rubric versions, observations, score revisions, calculation inputs, and evidence packets.
- [ ] Implement configurable priority mapping, thresholds, score bands, and complete scoring vectors.
- [ ] Implement score recalculation without re-execution and historical revision preservation.
- [ ] Implement review decisions, audited manual adjustments, reports, and mock consumer delivery.

## APIs, security, and frontend

- [x] Implement secured assessment intake endpoint.
- [ ] Implement secured CCAE resource APIs, filtering/pagination, roles, and authorization tests.
- [ ] Implement dashboard, assessment list/detail, scoring, review, integrations, audit, and administration Angular features.
- [ ] Implement frontend workflow, form, state, routing, and role-visibility tests.

## Operations and handover

- [ ] Implement health/readiness additions, fixture reset, local demo, and complete end-to-end workflow test.
- [ ] Produce final handover, project structure, API, database, and local-development references from the actual repository.
- [ ] Produce final honest implementation status and known-limitations report.
