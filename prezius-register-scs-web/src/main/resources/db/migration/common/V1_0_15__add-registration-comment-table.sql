CREATE TABLE IF NOT EXISTS registration_comment (
    id UUID PRIMARY KEY,
    registration_id UUID NOT NULL,
    comment TEXT NOT NULL,
    created_by_full_name VARCHAR,
    created_by_preferred_username VARCHAR,
    created_by_system BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_registration_id ON registration_comment(registration_id);