-- Story: US-001
-- V2: Create login_attempts table for brute-force lockout

CREATE TABLE login_attempts (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email            VARCHAR(255) NOT NULL,
    failed_count     INT          NOT NULL DEFAULT 0,
    locked_until     TIMESTAMP    NULL,
    last_attempt_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_login_attempts_email ON login_attempts (email);
