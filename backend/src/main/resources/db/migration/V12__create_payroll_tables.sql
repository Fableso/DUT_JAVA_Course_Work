CREATE TABLE payroll_calculations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    year            INT NOT NULL,
    month           INT NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    calculated_by   UUID REFERENCES users(id),
    calculated_at   TIMESTAMP,
    employee_count  INT NOT NULL DEFAULT 0,
    skipped_count   INT NOT NULL DEFAULT 0,
    total_gross     NUMERIC(14, 2) NOT NULL DEFAULT 0,
    total_net       NUMERIC(14, 2) NOT NULL DEFAULT 0,
    CONSTRAINT uq_payroll_period UNIQUE (year, month)
);

CREATE TABLE payroll_records (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    calculation_id  UUID NOT NULL REFERENCES payroll_calculations(id) ON DELETE CASCADE,
    employee_id     UUID NOT NULL REFERENCES employees(id),
    employee_number VARCHAR(20) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    gross_amount    NUMERIC(12, 2) NOT NULL,
    income_tax      NUMERIC(12, 2) NOT NULL,
    military_levy   NUMERIC(12, 2) NOT NULL,
    esv_employer    NUMERIC(12, 2) NOT NULL,
    net_amount      NUMERIC(12, 2) NOT NULL,
    CONSTRAINT uq_payroll_record_employee UNIQUE (calculation_id, employee_id)
);
