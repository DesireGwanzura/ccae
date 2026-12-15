CREATE TABLE IF NOT EXISTS ccae.review_decisions (
                                                     id BIGSERIAL PRIMARY KEY,
                                                     report_id BIGINT NOT NULL REFERENCES ccae.assessment_reports(id) ON DELETE CASCADE,
                                                     reviewer_email VARCHAR(255) NOT NULL,
                                                     decision VARCHAR(50) NOT NULL,
                                                     override_score DECIMAL(5,2),
                                                     comments TEXT NOT NULL,
                                                     reviewed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS ccae.webhook_events (
                                                   id BIGSERIAL PRIMARY KEY,
                                                   event_type VARCHAR(100) NOT NULL,
                                                   payload TEXT NOT NULL,
                                                   status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                                                   retry_count INT NOT NULL DEFAULT 0,
                                                   created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_review_report ON ccae.review_decisions(report_id);
CREATE INDEX idx_webhook_status ON ccae.webhook_events(status);
