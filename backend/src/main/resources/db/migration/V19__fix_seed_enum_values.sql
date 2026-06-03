-- V19: Fix invalid enum values introduced by V18 seed data

-- PayrollStatus: APPROVED does not exist → CONFIRMED
UPDATE payroll_calculations SET status = 'CONFIRMED' WHERE status = 'APPROVED';

-- LeaveType: DAY_OFF does not exist → VACATION
UPDATE leave_requests SET type = 'VACATION' WHERE type = 'DAY_OFF';

-- CycleType: only KPI and OKR exist
-- HALF_YEAR reviews → KPI cycles
UPDATE evaluation_cycles SET type = 'KPI' WHERE type = 'HALF_YEAR';
-- QUARTER reviews → OKR cycles
UPDATE evaluation_cycles SET type = 'OKR' WHERE type = 'QUARTER';
