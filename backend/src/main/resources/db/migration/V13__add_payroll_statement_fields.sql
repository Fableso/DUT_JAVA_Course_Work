-- Story: US-011
-- Add snapshot fields required for the payroll statement view.
-- vacation_days and sick_days are captured from leave records (US-013–015);
-- default 0 until leave management is implemented.
-- department_id / department_name are snapshotted at calculation time.

ALTER TABLE payroll_records
    ADD COLUMN department_id   UUID REFERENCES departments(id),
    ADD COLUMN department_name VARCHAR(255),
    ADD COLUMN vacation_days   INT NOT NULL DEFAULT 0,
    ADD COLUMN sick_days       INT NOT NULL DEFAULT 0;

CREATE INDEX idx_payroll_records_calc_dept ON payroll_records(calculation_id, department_id);
