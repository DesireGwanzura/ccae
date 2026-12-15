CREATE TABLE IF NOT EXISTS ccae.submissions (
                                                id BIGSERIAL PRIMARY KEY,
                                                assignment_id BIGINT NOT NULL REFERENCES ccae.assignments(id) ON DELETE RESTRICT,
                                                candidate_email VARCHAR(255) NOT NULL,
                                                submission_type VARCHAR(20) NOT NULL,
                                                source_location VARCHAR(1024) NOT NULL,
                                                source_fingerprint VARCHAR(64) NOT NULL,
                                                status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                                submitted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_submissions_assignment ON ccae.submissions(assignment_id);
CREATE INDEX idx_submissions_fingerprint ON ccae.submissions(source_fingerprint);
