-- Story: US-001, US-002
-- V1: Create users table

CREATE TABLE users (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                VARCHAR(255) UNIQUE NOT NULL,
    password_hash        VARCHAR(255) NOT NULL,
    role                 VARCHAR(50)  NOT NULL
                             CHECK (role IN ('ADMIN','HR_MANAGER','EMPLOYEE','DEPT_MANAGER','ACCOUNTANT')),
    is_active            BOOLEAN      NOT NULL DEFAULT true,
    must_change_password BOOLEAN      NOT NULL DEFAULT false,
    created_at           TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email    ON users (email);
CREATE INDEX idx_users_role     ON users (role);
CREATE INDEX idx_users_active   ON users (is_active);

INSERT INTO users (email, password_hash, role, is_active, must_change_password)
VALUES (
    'admin@hrms.local',
    '$2a$12$9k2N3pZvQ8F1sL5mX7tYRuWnB0cD4eA6hJ8iK2lM3oP5qR7sT9uV1',
    'ADMIN',
    true,
    true
);
