# CCAE implementation plan

## Baseline observed on 20 November 2026

- The application is a JHipster 9.4.0 Spring Boot application using Gradle and
  Flyway. Its current Java toolchain is configured for Java 21, despite the
  handover specifying Java 25. This must be reconciled before a production
  toolchain upgrade; it is not safe to change it as part of a domain feature.
- Flyway migrations V1–V3 provide the authentication foundation and the first
  `assessments` and `submissions` tables. Later database changes will be new,
  ordered migrations only.
- Assessment intake, idempotency, duplicate-submission protection, and the
  intake REST endpoint are present. The named integration suite currently
  succeeds, including the accepted-submission case.
- The Angular application remains the generated foundation. It has no CCAE
  feature routes or screens yet.
- The working tree contains broad, uncommitted migration/rename and intake
  work. New changes must not overwrite or reformat that work.

## Delivery sequence

### 1. Stabilise the foundation

1. Run the complete server test suite and record the result.
2. Confirm Flyway runs on a clean PostgreSQL-backed test context.
3. Remove diagnostic output from tests only after the failure has been
   independently reproduced or confirmed resolved.
4. Reconcile the Java 21/Java 25 decision in an ADR, including CI and runtime
   compatibility.

### 2. Establish the durable processing backbone

Add a single forward-only migration batch and the corresponding modules for:

- immutable processing attempts and lifecycle history;
- outbox events with durable work records before dispatch;
- source provenance and evidence references;
- integration call log and audit events;
- explicit retries rather than overwriting prior attempts.

The assessment lifecycle is implemented as validated transitions:

`RECEIVED -> SOURCE_ACQUISITION -> VERIFYING -> VERIFICATION_COMPLETED -> EXECUTING -> SCORING -> AWAITING_REVIEW -> COMPLETED`.

Failed terminal states and retryable states are defined per stage. Each change
is protected by optimistic locking and has an audit record.

### 3. Introduce replaceable integrations

Define ports in `org.enviro.ccae.integrations` and mock adapters for consumer,
Document Service, GitHub, execution, messaging, and notification concerns.
Adapters are selected by configuration and record calls through the integration
monitoring module. Mock source repositories and document artifacts live outside
the database; CCAE stores only metadata, checksums, and references.

### 4. Build deterministic assessment processing

1. Source acquisition resolves an immutable revision and computes a checksum.
2. Rule-based verification creates versioned findings and evidence.
3. An isolated worker adapter executes Maven/Gradle projects, or returns an
   explicitly labelled deterministic simulation result when no worker is
   configured. Candidate code is never executed in the application JVM.
4. The scoring service uses persisted rubric/rule versions and recorded inputs
   only. It produces reproducible score breakdowns and critical-failure
   decisions without AI.
5. Processing stops in the review queue; reviewers can approve, reject, return
   for rework, or make justified, audited score adjustments.

The mandatory calculation, decision-routing, evidence, revision, and test-vector
rules are defined in [SCORING_SPECIFICATION.md](SCORING_SPECIFICATION.md). The
implementation must retain immutable execution observations, keep scoring
revisions separate, use decimal arithmetic, preserve unassessed and
infrastructure outcomes, and evaluate critical gates independently of score.

### 5. Expose secured APIs and frontend workflows

API additions follow the existing `/api` convention, resource nouns, HTTP
semantics, pagination/filtering, correlation identifiers, and structured
problem responses. Endpoints are role-authorized in the backend for the CCAE
roles, not merely hidden in the Angular UI.

The Angular delivery order is dashboard, assessment list/detail, review queue,
integration monitoring, audit, and configuration administration. Every view is
fed by backend data and every action invokes a working endpoint.

### 6. Reporting, demonstration, and hardening

Add structured report generation through the Document Service port, resettable
fixtures, a repeatable local walkthrough, authorization tests, adapter contract
tests, workflow/failure/retry tests, scoring reproducibility tests, and
execution-boundary tests. Maintain architecture, lifecycle, database, security,
adapter, scoring, verification, review, local-development, and deployment
documentation alongside each module.

## Engineering conventions

- Keep domain entities in their module `domain` packages and repositories in
  `org.enviro.ccae.repository`; retain the existing ArchUnit boundaries.
- Use `AbstractAuditingEntity<UUID>`, explicit foreign keys and indexes, and
  forward-only Flyway migrations.
- Keep controllers thin, validate input at the boundary, and put orchestration
  in services.
- Use immutable API DTOs, explicit names, four-space indentation, standard
  Spring constructor injection, and no wildcard imports.
- Model external identifiers as opaque values and never add candidate, tenant,
  project, partition, or document-storage ownership to CCAE.
