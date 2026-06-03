-- Story: US-006 — Звільнення співробітника
-- ADR-005: Add dismissal_date and dismissal_reason columns to employees table

ALTER TABLE employees
    ADD COLUMN dismissal_date   DATE          NULL,
    ADD COLUMN dismissal_reason VARCHAR(1000) NULL;
