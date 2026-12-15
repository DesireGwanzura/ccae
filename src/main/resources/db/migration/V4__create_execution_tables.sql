CREATE TABLE IF NOT EXISTS ccae.execution_jobs (
                                                   id BIGSERIAL PRIMARY KEY,
                                                   submission_id BIGINT NOT NULL REFERENCES ccae.submissions(id) ON DELETE CASCADE,
                                                   build_tool VARCHAR(30) NOT NULL,
                                                   target_java_version INT NOT NULL DEFAULT 21,
                                                   status VARCHAR(50) NOT NULL DEFAULT 'QUEUED',
                                                   timeout_seconds INT NOT NULL DEFAULT 300,
                                                   max_memory_mb INT NOT NULL DEFAULT 1024,
                                                   build_output TEXT,
                                                   exit_code INT,
                                                   started_at TIMESTAMP WITH TIME ZONE,
                                                   completed_at TIMESTAMP WITH TIME ZONE,
                                                   created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_execution_submission_id ON ccae.execution_jobs(submission_id);
CREATE INDEX idx_execution_status ON ccae.execution_jobs(status);
