CREATE TABLE salary_records (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id     UUID        NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    amount          DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    effective_date  DATE        NOT NULL,
    changed_by      UUID        NOT NULL REFERENCES users(id),
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_salary_records_employee_effective
    ON salary_records (employee_id, effective_date DESC, created_at DESC);
