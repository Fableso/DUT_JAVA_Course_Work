-- V6__create_employee_change_history.sql
-- Story: US-005

CREATE TABLE employee_change_history (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id   UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    changed_by    UUID NOT NULL REFERENCES users(id),
    field_name    VARCHAR(50) NOT NULL,
    old_value     TEXT,
    new_value     TEXT,
    old_label     VARCHAR(255),
    new_label     VARCHAR(255),
    changed_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_change_history_employee_id ON employee_change_history(employee_id);
CREATE INDEX idx_change_history_changed_at  ON employee_change_history(changed_at DESC);
