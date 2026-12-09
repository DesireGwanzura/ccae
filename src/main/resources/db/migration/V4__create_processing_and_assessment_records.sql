ALTER TABLE assessments DROP CONSTRAINT ck_assessments_status;
ALTER TABLE assessments ADD CONSTRAINT ck_assessments_status CHECK (
    status IN ('RECEIVED', 'SOURCE_ACQUISITION', 'VERIFYING', 'VERIFICATION_COMPLETED',
        'EXECUTING', 'SCORING', 'AWAITING_REVIEW', 'COMPLETED', 'FAILED')
);

CREATE TABLE assessment_attempts (
    id UUID PRIMARY KEY,
    assessment_id UUID NOT NULL REFERENCES assessments (id),
    attempt_number INTEGER NOT NULL,
    status VARCHAR(40) NOT NULL,
    source_revision VARCHAR(255),
    source_checksum VARCHAR(128),
    failure_classification VARCHAR(80),
    failure_detail TEXT,
    started_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ux_attempts_assessment_number UNIQUE (assessment_id, attempt_number)
);
CREATE INDEX ix_attempts_assessment_status ON assessment_attempts (assessment_id, status);

CREATE TABLE execution_runs (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES assessment_attempts (id),
    execution_environment VARCHAR(100) NOT NULL,
    test_suite_version VARCHAR(100) NOT NULL,
    execution_configuration_version VARCHAR(100) NOT NULL,
    status VARCHAR(40) NOT NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    started_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    duration_millis BIGINT,
    log_evidence_reference VARCHAR(1024),
    failure_classification VARCHAR(80),
    failure_detail TEXT,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE INDEX ix_execution_runs_attempt ON execution_runs (attempt_id, started_at);

CREATE TABLE rubrics (
    id UUID PRIMARY KEY,
    rubric_key VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE TABLE rubric_versions (
    id UUID PRIMARY KEY,
    rubric_id UUID NOT NULL REFERENCES rubrics (id),
    version_number INTEGER NOT NULL,
    status VARCHAR(30) NOT NULL,
    scoring_algorithm_version VARCHAR(100) NOT NULL,
    threshold_percentage NUMERIC(7,4),
    configuration JSONB NOT NULL,
    published_at TIMESTAMP,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ux_rubric_versions_number UNIQUE (rubric_id, version_number)
);
CREATE TABLE rubric_requirements (
    id UUID PRIMARY KEY,
    rubric_version_id UUID NOT NULL REFERENCES rubric_versions (id),
    requirement_key VARCHAR(100) NOT NULL,
    competency VARCHAR(255),
    title VARCHAR(255) NOT NULL,
    priority VARCHAR(2) NOT NULL,
    included BOOLEAN NOT NULL DEFAULT TRUE,
    critical BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ux_rubric_requirement_key UNIQUE (rubric_version_id, requirement_key)
);
CREATE TABLE rubric_tests (
    id UUID PRIMARY KEY,
    requirement_id UUID NOT NULL REFERENCES rubric_requirements (id),
    test_key VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    priority VARCHAR(2) NOT NULL,
    included BOOLEAN NOT NULL DEFAULT TRUE,
    critical BOOLEAN NOT NULL DEFAULT FALSE,
    critical_minimum_percentage NUMERIC(7,4),
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ux_rubric_test_key UNIQUE (requirement_id, test_key)
);

CREATE TABLE observations (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES assessment_attempts (id),
    execution_run_id UUID REFERENCES execution_runs (id),
    rubric_test_id UUID REFERENCES rubric_tests (id),
    status VARCHAR(40) NOT NULL,
    achieved_value NUMERIC(18,8),
    maximum_value NUMERIC(18,8),
    percentage NUMERIC(18,12),
    failure_classification VARCHAR(80),
    detail TEXT,
    evidence_reference VARCHAR(1024),
    observed_at TIMESTAMP NOT NULL,
    provenance JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE INDEX ix_observations_attempt ON observations (attempt_id, observed_at);

CREATE TABLE scoring_revisions (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES assessment_attempts (id),
    rubric_version_id UUID NOT NULL REFERENCES rubric_versions (id),
    previous_revision_id UUID REFERENCES scoring_revisions (id),
    revision_number INTEGER NOT NULL,
    scoring_algorithm_version VARCHAR(100) NOT NULL,
    overall_percentage NUMERIC(18,12),
    disposition VARCHAR(80) NOT NULL,
    calculation_input JSONB NOT NULL,
    calculation_output JSONB NOT NULL,
    calculated_at TIMESTAMP NOT NULL,
    calculation_reason VARCHAR(1024) NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ux_scoring_revision_number UNIQUE (attempt_id, revision_number)
);

CREATE TABLE evidence_references (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES assessment_attempts (id),
    evidence_type VARCHAR(80) NOT NULL,
    external_reference VARCHAR(1024) NOT NULL,
    checksum VARCHAR(128),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    captured_at TIMESTAMP NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE TABLE review_records (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES assessment_attempts (id),
    scoring_revision_id UUID REFERENCES scoring_revisions (id),
    status VARCHAR(40) NOT NULL,
    comment TEXT,
    automated_score NUMERIC(18,12),
    adjusted_score NUMERIC(18,12),
    adjustment_reason TEXT,
    reviewed_at TIMESTAMP NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    occurred_at TIMESTAMP NOT NULL,
    dispatched_at TIMESTAMP,
    attempt_count INTEGER NOT NULL DEFAULT 0,
    last_error TEXT,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE INDEX ix_outbox_pending ON outbox_events (dispatched_at, occurred_at);
CREATE TABLE audit_events (
    id UUID PRIMARY KEY,
    assessment_id UUID REFERENCES assessments (id),
    event_type VARCHAR(100) NOT NULL,
    detail JSONB NOT NULL,
    occurred_at TIMESTAMP NOT NULL,
    actor VARCHAR(100) NOT NULL,
    correlation_id VARCHAR(100),
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE TABLE integration_calls (
    id UUID PRIMARY KEY,
    adapter_name VARCHAR(100) NOT NULL,
    operation VARCHAR(100) NOT NULL,
    scenario VARCHAR(100),
    status VARCHAR(40) NOT NULL,
    request_summary JSONB NOT NULL,
    response_summary JSONB,
    failure_detail TEXT,
    occurred_at TIMESTAMP NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP
);
CREATE INDEX ix_integration_calls_adapter_time ON integration_calls (adapter_name, occurred_at);
