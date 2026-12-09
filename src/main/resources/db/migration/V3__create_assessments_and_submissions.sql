CREATE TABLE assessments (
    id UUID PRIMARY KEY,
    consumer_system VARCHAR(100) NOT NULL,
    external_candidate_reference VARCHAR(255) NOT NULL,
    external_assignment_reference VARCHAR(255) NOT NULL,
    status VARCHAR(40) NOT NULL,
    received_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT ck_assessments_status CHECK (
        status IN (
            'RECEIVED',
            'QUEUED',
            'SOURCE_ACQUISITION',
            'VERIFYING',
            'VERIFICATION_COMPLETED',
            'AWAITING_REVIEW',
            'COMPLETED',
            'FAILED'
        )
    )
);

CREATE TABLE submissions (
    id UUID PRIMARY KEY,
    assessment_id UUID NOT NULL,
    consumer_system VARCHAR(100) NOT NULL,
    consumer_submission_reference VARCHAR(255) NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL,
    source_type VARCHAR(30) NOT NULL,
    source_locator VARCHAR(2048) NOT NULL,
    source_revision VARCHAR(255),
    source_metadata TEXT,
    status VARCHAR(40) NOT NULL,
    submitted_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(50) NOT NULL,
    created_date TIMESTAMP,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT fk_submissions_assessment
        FOREIGN KEY (assessment_id) REFERENCES assessments (id),
    CONSTRAINT ux_submissions_assessment UNIQUE (assessment_id),
    CONSTRAINT ux_submissions_consumer_reference
        UNIQUE (consumer_system, consumer_submission_reference),
    CONSTRAINT ux_submissions_idempotency
        UNIQUE (consumer_system, idempotency_key),
    CONSTRAINT ck_submissions_source_type
        CHECK (source_type IN ('GITHUB', 'DOCUMENT_SERVICE')),
    CONSTRAINT ck_submissions_status
        CHECK (
            status IN (
                'ACCEPTED',
                'SOURCE_ACQUISITION_PENDING',
                'SOURCE_ACQUIRED',
                'SOURCE_ACQUISITION_FAILED'
            )
        )
);

CREATE INDEX ix_assessments_status ON assessments (status);
CREATE INDEX ix_assessments_assignment
    ON assessments (consumer_system, external_assignment_reference);
CREATE INDEX ix_submissions_assessment_id ON submissions (assessment_id);
CREATE INDEX ix_submissions_submitted_at ON submissions (submitted_at);
