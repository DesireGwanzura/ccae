CREATE SCHEMA IF NOT EXISTS ccae;

-- Core audit log table for system events
CREATE TABLE IF NOT EXISTS ccae.system_audit_log (
                                                     id BIGSERIAL PRIMARY KEY,
                                                     event_type VARCHAR(50) NOT NULL,
                                                     description TEXT NOT NULL,
                                                     created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

INSERT INTO ccae.system_audit_log (event_type, description)
VALUES ('SYSTEM_INIT', 'CCAE Foundation module initialized successfully');
