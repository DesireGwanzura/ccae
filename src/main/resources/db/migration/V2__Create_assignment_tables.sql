CREATE TABLE IF NOT EXISTS ccae.assignments (
                                                id BIGSERIAL PRIMARY KEY,
                                                title VARCHAR(255) NOT NULL,
                                                description TEXT NOT NULL,
                                                version INT NOT NULL DEFAULT 1,
                                                status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
                                                created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                                updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS ccae.rubric_items (
                                                 id BIGSERIAL PRIMARY KEY,
                                                 assignment_id BIGINT NOT NULL REFERENCES ccae.assignments(id) ON DELETE CASCADE,
                                                 category VARCHAR(100) NOT NULL,
                                                 criterion VARCHAR(255) NOT NULL,
                                                 max_score INT NOT NULL,
                                                 weight DECIMAL(5,2) NOT NULL DEFAULT 1.00
);

CREATE INDEX idx_rubric_assignment_id ON ccae.rubric_items(assignment_id);
