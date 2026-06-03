-- V5__create_employees.sql
-- Story: US-004

CREATE SEQUENCE employee_number_seq START 1 INCREMENT 1;

CREATE TABLE employees (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_number   VARCHAR(20) UNIQUE NOT NULL,
    first_name        VARCHAR(100) NOT NULL,
    last_name         VARCHAR(100) NOT NULL,
    middle_name       VARCHAR(100),
    date_of_birth     DATE NOT NULL,
    gender            VARCHAR(10),
    email             VARCHAR(255) UNIQUE NOT NULL,
    phone             VARCHAR(20) NOT NULL,
    address           TEXT,
    tax_id            CHAR(10) NOT NULL,
    passport_number   VARCHAR(20) NOT NULL,
    department_id     UUID NOT NULL REFERENCES departments(id),
    position_id       UUID NOT NULL REFERENCES positions(id),
    user_id           UUID UNIQUE REFERENCES users(id),
    hire_date         DATE NOT NULL,
    employment_type   VARCHAR(20) NOT NULL,
    salary            NUMERIC(12, 2),
    active            BOOLEAN NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_employees_department_id ON employees(department_id);
CREATE INDEX idx_employees_position_id ON employees(position_id);
CREATE INDEX idx_employees_user_id ON employees(user_id);
CREATE INDEX idx_employees_active ON employees(active);
