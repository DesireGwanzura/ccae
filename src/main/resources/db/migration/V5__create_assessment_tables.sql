CREATE TABLE IF NOT EXISTS ccae.assessment_results (
                                                       id BIGSERIAL PRIMARY KEY,
                                                       execution_job_id BIGINT NOT NULL REFERENCES ccae.execution_jobs(id) ON DELETE CASCADE,
                                                       total_tests INT NOT NULL DEFAULT 0,
                                                       passed_tests INT NOT NULL DEFAULT 0,
                                                       failed_tests INT NOT NULL DEFAULT 0,
                                                       skipped_tests INT NOT NULL DEFAULT 0,
                                                       protected_tests_passed BOOLEAN NOT NULL DEFAULT FALSE,
                                                       quality_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
                                                       final_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
                                                       feedback_summary TEXT,
                                                       assessed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS ccae.rubric_scores (
                                                  id BIGSERIAL PRIMARY KEY,
                                                  assessment_result_id BIGINT NOT NULL REFERENCES ccae.assessment_results(id) ON DELETE CASCADE,
                                                  rubric_item_id BIGINT NOT NULL REFERENCES ccae.rubric_items(id) ON DELETE RESTRICT,
                                                  score_awarded DECIMAL(5,2) NOT NULL,
                                                  notes TEXT
);

CREATE INDEX idx_assessment_job_id ON ccae.assessment_results(execution_job_id);
CREATE INDEX idx_rubric_score_assessment ON ccae.rubric_scores(assessment_result_id);
