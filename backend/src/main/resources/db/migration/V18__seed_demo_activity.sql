-- V18: Seed demo activity — leave requests, payroll calculations, performance cycles
-- All inserts are idempotent via ON CONFLICT DO NOTHING.

-- ─── Leave Requests ───────────────────────────────────────────────────────────
-- Approved vacation for Alice Johnson (EMP-00005)
INSERT INTO leave_requests (id, employee_id, type, start_date, end_date, days_count, status, rejection_reason, created_at, updated_at)
VALUES
  ('55555555-0000-0000-0000-000000000001',
   '44444444-0000-0000-0000-000000000005',
   'VACATION', '2025-07-14', '2025-07-25', 10, 'APPROVED', NULL,
   '2025-06-20 09:00:00', '2025-06-21 10:00:00'),

  ('55555555-0000-0000-0000-000000000002',
   '44444444-0000-0000-0000-000000000006',
   'VACATION', '2025-08-04', '2025-08-15', 10, 'APPROVED', NULL,
   '2025-07-01 11:00:00', '2025-07-02 14:00:00'),

  ('55555555-0000-0000-0000-000000000003',
   '44444444-0000-0000-0000-000000000007',
   'SICK_LEAVE', '2025-09-10', '2025-09-12', 3, 'APPROVED', NULL,
   '2025-09-10 08:00:00', '2025-09-10 09:00:00'),

  -- Pending vacation request from David Brown
  ('55555555-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000008',
   'VACATION', '2026-06-16', '2026-06-27', 10, 'PENDING', NULL,
   '2026-06-01 10:00:00', '2026-06-01 10:00:00'),

  -- Rejected request from Emma Davis
  ('55555555-0000-0000-0000-000000000005',
   '44444444-0000-0000-0000-000000000009',
   'VACATION', '2025-12-22', '2026-01-09', 14, 'REJECTED',
   'Department workload too high during this period',
   '2025-11-15 14:00:00', '2025-11-16 09:00:00'),

  -- Approved sick leave for Frank Wilson
  ('55555555-0000-0000-0000-000000000006',
   '44444444-0000-0000-0000-000000000010',
   'SICK_LEAVE', '2026-02-03', '2026-02-05', 3, 'APPROVED', NULL,
   '2026-02-03 07:30:00', '2026-02-03 10:00:00'),

  -- Approved vacation for HR Manager Helen Roberts
  ('55555555-0000-0000-0000-000000000007',
   '44444444-0000-0000-0000-000000000001',
   'VACATION', '2025-08-18', '2025-08-29', 10, 'APPROVED', NULL,
   '2025-07-25 16:00:00', '2025-07-26 11:00:00'),

  -- Pending extra day off for Bob Smith
  ('55555555-0000-0000-0000-000000000008',
   '44444444-0000-0000-0000-000000000006',
   'DAY_OFF', '2026-06-13', '2026-06-13', 1, 'PENDING', NULL,
   '2026-06-02 08:00:00', '2026-06-02 08:00:00')

ON CONFLICT (id) DO NOTHING;

-- Update leave balance used_days for approved requests
UPDATE leave_balances
SET used_days = 10
WHERE employee_id = '44444444-0000-0000-0000-000000000005' AND year = 2025;

UPDATE leave_balances
SET used_days = 10
WHERE employee_id = '44444444-0000-0000-0000-000000000006' AND year = 2025;

UPDATE leave_balances
SET used_days = 3
WHERE employee_id = '44444444-0000-0000-0000-000000000007' AND year = 2025;

UPDATE leave_balances
SET used_days = 10
WHERE employee_id = '44444444-0000-0000-0000-000000000001' AND year = 2025;

UPDATE leave_balances
SET used_days = 3
WHERE employee_id = '44444444-0000-0000-0000-000000000010' AND year = 2026;

-- ─── Salary Records (history) ─────────────────────────────────────────────────
-- Reference the admin user for changed_by (UUID from V1 migration)
INSERT INTO salary_records (id, employee_id, amount, effective_date, changed_by, created_at)
SELECT
  ('66666666-0000-0000-0000-' || lpad(seq::text, 12, '0'))::UUID,
  emp_id::UUID,
  amount,
  eff_date::DATE,
  (SELECT id FROM users WHERE email = 'admin@hrms.local'),
  NOW()
FROM (VALUES
  (1,  '44444444-0000-0000-0000-000000000001', 80000, '2020-01-15'),
  (2,  '44444444-0000-0000-0000-000000000001', 85000, '2023-01-01'),
  (3,  '44444444-0000-0000-0000-000000000003', 110000, '2019-06-01'),
  (4,  '44444444-0000-0000-0000-000000000003', 120000, '2022-06-01'),
  (5,  '44444444-0000-0000-0000-000000000005', 88000, '2022-01-10'),
  (6,  '44444444-0000-0000-0000-000000000005', 95000, '2024-01-01'),
  (7,  '44444444-0000-0000-0000-000000000006', 65000, '2023-03-15'),
  (8,  '44444444-0000-0000-0000-000000000006', 72000, '2025-03-15')
) AS t(seq, emp_id, amount, eff_date)
ON CONFLICT (id) DO NOTHING;

-- ─── Payroll Calculations ─────────────────────────────────────────────────────
-- Three finalized payrolls (Jan–Mar 2026) + one draft for current month
INSERT INTO payroll_calculations (id, year, month, status, calculated_by, calculated_at,
                                  employee_count, skipped_count, total_gross, total_net)
VALUES
  ('77777777-0000-0000-0000-000000000001', 2026, 1, 'APPROVED',
   (SELECT id FROM users WHERE email = 'admin@hrms.local'),
   '2026-01-31 18:00:00', 10, 0, 848000.00, 696970.00),

  ('77777777-0000-0000-0000-000000000002', 2026, 2, 'APPROVED',
   (SELECT id FROM users WHERE email = 'admin@hrms.local'),
   '2026-02-28 18:00:00', 10, 0, 848000.00, 696970.00),

  ('77777777-0000-0000-0000-000000000003', 2026, 3, 'APPROVED',
   (SELECT id FROM users WHERE email = 'admin@hrms.local'),
   '2026-03-31 18:00:00', 10, 0, 848000.00, 696970.00),

  ('77777777-0000-0000-0000-000000000004', 2026, 4, 'DRAFT',
   (SELECT id FROM users WHERE email = 'admin@hrms.local'),
   '2026-04-30 17:00:00', 10, 0, 848000.00, 696970.00),

  ('77777777-0000-0000-0000-000000000005', 2026, 5, 'DRAFT',
   (SELECT id FROM users WHERE email = 'admin@hrms.local'),
   '2026-05-31 17:00:00', 10, 0, 848000.00, 696970.00)

ON CONFLICT ON CONSTRAINT uq_payroll_period DO NOTHING;

-- ─── Payroll Records for January 2026 ─────────────────────────────────────────
-- tax rates: income tax 18%, military levy 5%, ESV employer 22%
-- net = gross * (1 - 0.18 - 0.05) = gross * 0.77
INSERT INTO payroll_records (
  id, calculation_id, employee_id, employee_number, full_name,
  gross_amount, income_tax, military_levy, esv_employer, net_amount,
  department_id, department_name, vacation_days, sick_days
)
SELECT
  ('88888888-0000-0000-0000-' || lpad(seq::text, 12, '0'))::UUID,
  '77777777-0000-0000-0000-000000000001',
  emp_id::UUID,
  emp_num,
  full_name,
  gross,
  round(gross * 0.18, 2),
  round(gross * 0.05, 2),
  round(gross * 0.22, 2),
  round(gross * 0.77, 2),
  dept_id::UUID,
  dept_name,
  vac_days,
  sick_days
FROM (VALUES
  (1,  '44444444-0000-0000-0000-000000000001', 'EMP-00001', 'Helen Roberts',   85000, '11111111-0000-0000-0000-000000000002', 'Human Resources',  0, 0),
  (2,  '44444444-0000-0000-0000-000000000002', 'EMP-00002', 'Sophia Green',    65000, '11111111-0000-0000-0000-000000000002', 'Human Resources',  0, 0),
  (3,  '44444444-0000-0000-0000-000000000003', 'EMP-00003', 'Michael Turner', 120000, '11111111-0000-0000-0000-000000000001', 'Engineering',      0, 0),
  (4,  '44444444-0000-0000-0000-000000000004', 'EMP-00004', 'Laura Martinez',  75000, '11111111-0000-0000-0000-000000000003', 'Finance',          0, 0),
  (5,  '44444444-0000-0000-0000-000000000005', 'EMP-00005', 'Alice Johnson',   95000, '11111111-0000-0000-0000-000000000001', 'Engineering',      0, 0),
  (6,  '44444444-0000-0000-0000-000000000006', 'EMP-00006', 'Bob Smith',       72000, '11111111-0000-0000-0000-000000000001', 'Engineering',      0, 0),
  (7,  '44444444-0000-0000-0000-000000000007', 'EMP-00007', 'Carol White',     88000, '11111111-0000-0000-0000-000000000004', 'Product',          0, 0),
  (8,  '44444444-0000-0000-0000-000000000008', 'EMP-00008', 'David Brown',     78000, '11111111-0000-0000-0000-000000000004', 'Product',          0, 0),
  (9,  '44444444-0000-0000-0000-000000000009', 'EMP-00009', 'Emma Davis',      68000, '11111111-0000-0000-0000-000000000005', 'Operations',       0, 0),
  (10, '44444444-0000-0000-0000-000000000010', 'EMP-00010', 'Frank Wilson',    62000, '11111111-0000-0000-0000-000000000003', 'Finance',          0, 0)
) AS t(seq, emp_id, emp_num, full_name, gross, dept_id, dept_name, vac_days, sick_days)
ON CONFLICT ON CONSTRAINT uq_payroll_record_employee DO NOTHING;

-- February 2026 — Alice took vacation (10 days → 1 vacation_days deducted)
INSERT INTO payroll_records (
  id, calculation_id, employee_id, employee_number, full_name,
  gross_amount, income_tax, military_levy, esv_employer, net_amount,
  department_id, department_name, vacation_days, sick_days
)
SELECT
  ('99999999-0000-0000-0000-' || lpad(seq::text, 12, '0'))::UUID,
  '77777777-0000-0000-0000-000000000002',
  emp_id::UUID,
  emp_num,
  full_name,
  gross,
  round(gross * 0.18, 2),
  round(gross * 0.05, 2),
  round(gross * 0.22, 2),
  round(gross * 0.77, 2),
  dept_id::UUID,
  dept_name,
  vac_days,
  sick_days
FROM (VALUES
  (1,  '44444444-0000-0000-0000-000000000001', 'EMP-00001', 'Helen Roberts',   85000, '11111111-0000-0000-0000-000000000002', 'Human Resources',  0, 0),
  (2,  '44444444-0000-0000-0000-000000000002', 'EMP-00002', 'Sophia Green',    65000, '11111111-0000-0000-0000-000000000002', 'Human Resources',  0, 0),
  (3,  '44444444-0000-0000-0000-000000000003', 'EMP-00003', 'Michael Turner', 120000, '11111111-0000-0000-0000-000000000001', 'Engineering',      0, 0),
  (4,  '44444444-0000-0000-0000-000000000004', 'EMP-00004', 'Laura Martinez',  75000, '11111111-0000-0000-0000-000000000003', 'Finance',          0, 0),
  (5,  '44444444-0000-0000-0000-000000000005', 'EMP-00005', 'Alice Johnson',   95000, '11111111-0000-0000-0000-000000000001', 'Engineering',      3, 0),
  (6,  '44444444-0000-0000-0000-000000000006', 'EMP-00006', 'Bob Smith',       72000, '11111111-0000-0000-0000-000000000001', 'Engineering',      0, 0),
  (7,  '44444444-0000-0000-0000-000000000007', 'EMP-00007', 'Carol White',     88000, '11111111-0000-0000-0000-000000000004', 'Product',          0, 0),
  (8,  '44444444-0000-0000-0000-000000000008', 'EMP-00008', 'David Brown',     78000, '11111111-0000-0000-0000-000000000004', 'Product',          0, 0),
  (9,  '44444444-0000-0000-0000-000000000009', 'EMP-00009', 'Emma Davis',      68000, '11111111-0000-0000-0000-000000000005', 'Operations',       0, 0),
  (10, '44444444-0000-0000-0000-000000000010', 'EMP-00010', 'Frank Wilson',    62000, '11111111-0000-0000-0000-000000000003', 'Finance',          0, 3)
) AS t(seq, emp_id, emp_num, full_name, gross, dept_id, dept_name, vac_days, sick_days)
ON CONFLICT ON CONSTRAINT uq_payroll_record_employee DO NOTHING;

-- ─── Performance Evaluation Cycles ────────────────────────────────────────────
INSERT INTO evaluation_cycles (id, name, type, start_date, end_date, status, created_at)
VALUES
  ('aaaaaaaa-0000-0000-0000-000000000001',
   'H1 2025 Performance Review', 'HALF_YEAR',
   '2025-01-01', '2025-06-30', 'COMPLETED', '2024-12-01 10:00:00'),

  ('aaaaaaaa-0000-0000-0000-000000000002',
   'H2 2025 Performance Review', 'HALF_YEAR',
   '2025-07-01', '2025-12-31', 'COMPLETED', '2025-06-15 10:00:00'),

  ('aaaaaaaa-0000-0000-0000-000000000003',
   'Q1 2026 OKR Review', 'QUARTER',
   '2026-01-01', '2026-03-31', 'COMPLETED', '2025-12-15 10:00:00'),

  ('aaaaaaaa-0000-0000-0000-000000000004',
   'Q2 2026 OKR Review', 'QUARTER',
   '2026-04-01', '2026-06-30', 'ACTIVE', '2026-03-20 10:00:00')

ON CONFLICT (id) DO NOTHING;

-- ─── Employee Metrics for Q2 2026 cycle ───────────────────────────────────────
INSERT INTO employee_metrics (id, cycle_id, employee_id, name, description, weight, objective, created_at)
VALUES
  -- Alice Johnson metrics
  ('bbbbbbbb-0000-0000-0000-000000000001',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000005',
   'Feature delivery', 'Number of features shipped on time', 40,
   'Deliver 3 major features by end of Q2', NOW()),

  ('bbbbbbbb-0000-0000-0000-000000000002',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000005',
   'Code quality', 'Code review score and test coverage', 30,
   'Maintain >80% test coverage, zero critical bugs', NOW()),

  ('bbbbbbbb-0000-0000-0000-000000000003',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000005',
   'Team collaboration', 'Peer review participation and knowledge sharing', 30,
   'Conduct 2 internal tech talks', NOW()),

  -- Michael Turner (Eng Manager) metrics
  ('bbbbbbbb-0000-0000-0000-000000000004',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000003',
   'Team performance', 'Engineering team velocity and quality', 50,
   'Increase team velocity by 20%', NOW()),

  ('bbbbbbbb-0000-0000-0000-000000000005',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000003',
   'Hiring', 'Technical hiring pipeline', 30,
   'Hire 2 senior engineers by June 30', NOW()),

  ('bbbbbbbb-0000-0000-0000-000000000006',
   'aaaaaaaa-0000-0000-0000-000000000004',
   '44444444-0000-0000-0000-000000000003',
   'Process improvement', 'CI/CD and development process improvements', 20,
   'Reduce build time by 30%', NOW())

ON CONFLICT (id) DO NOTHING;

-- ─── Performance Ratings (completed Q1 2026 cycle) ────────────────────────────
INSERT INTO employee_metrics (id, cycle_id, employee_id, name, description, weight, objective, created_at)
VALUES
  ('cccccccc-0000-0000-0000-000000000001',
   'aaaaaaaa-0000-0000-0000-000000000003',
   '44444444-0000-0000-0000-000000000005',
   'Feature delivery', 'Number of features shipped on time', 40,
   'Deliver 2 major features by end of Q1', NOW()),

  ('cccccccc-0000-0000-0000-000000000002',
   'aaaaaaaa-0000-0000-0000-000000000003',
   '44444444-0000-0000-0000-000000000005',
   'Code quality', 'Code review score and test coverage', 60,
   'Maintain >75% test coverage', NOW())

ON CONFLICT (id) DO NOTHING;

INSERT INTO performance_ratings (id, metric_id, employee_id, score, comment, status,
                                  rated_by_employee_id, created_at, updated_at)
VALUES
  ('dddddddd-0000-0000-0000-000000000001',
   'cccccccc-0000-0000-0000-000000000001',
   '44444444-0000-0000-0000-000000000005',
   4, 'Delivered all planned features 1 week early. Excellent execution.',
   'SUBMITTED', '44444444-0000-0000-0000-000000000003',
   '2026-03-28 14:00:00', '2026-03-28 14:00:00'),

  ('dddddddd-0000-0000-0000-000000000002',
   'cccccccc-0000-0000-0000-000000000002',
   '44444444-0000-0000-0000-000000000005',
   5, 'Test coverage increased from 72% to 89%. Zero production incidents this quarter.',
   'SUBMITTED', '44444444-0000-0000-0000-000000000003',
   '2026-03-28 14:30:00', '2026-03-28 14:30:00')

ON CONFLICT (id) DO NOTHING;
