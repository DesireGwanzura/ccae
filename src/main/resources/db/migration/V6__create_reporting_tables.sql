CREATE TABLE IF NOT EXISTS ccae.assessment_reports (
                                                       id BIGSERIAL PRIMARY KEY,
                                                       assessment_result_id BIGINT NOT NULL REFERENCES ccae.assessment_results(id) ON DELETE CASCADE,
                                                       report_reference VARCHAR(100) NOT NULL UNIQUE,
                                                       candidate_email VARCHAR(255) NOT NULL,
                                                       overall_status VARCHAR(50) NOT NULL,
                                                       summary_notes TEXT,
                                                       generated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS ccae.finding_evidences (
                                                      id BIGSERIAL PRIMARY KEY,
                                                      report_id BIGINT NOT NULL REFERENCES ccae.assessment_reports(id) ON DELETE CASCADE,
                                                      severity VARCHAR(20) NOT NULL,
                                                      category VARCHAR(100) NOT NULL,
                                                      description TEXT NOT NULL,
                                                      file_path VARCHAR(512),
                                                      line_number INT,
                                                      snippet TEXT
);

CREATE INDEX idx_reports_assessment ON ccae.assessment_reports(assessment_result_id);
CREATE INDEX idx_evidence_report ON ccae.finding_evidences(report_id);
