-- V17: Seed demo data — departments, positions, users, employees, leave balances

-- ─── Departments ──────────────────────────────────────────────────────────────
INSERT INTO departments (id, name, description, created_at, updated_at) VALUES
  ('11111111-0000-0000-0000-000000000001', 'Engineering',      'Software development and architecture',      NOW(), NOW()),
  ('11111111-0000-0000-0000-000000000002', 'Human Resources',  'People operations and talent management',    NOW(), NOW()),
  ('11111111-0000-0000-0000-000000000003', 'Finance',          'Financial planning, payroll and accounting', NOW(), NOW()),
  ('11111111-0000-0000-0000-000000000004', 'Product',          'Product management and design',              NOW(), NOW()),
  ('11111111-0000-0000-0000-000000000005', 'Operations',       'Business operations and logistics',          NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

-- ─── Positions ────────────────────────────────────────────────────────────────
INSERT INTO positions (id, title, created_at, updated_at) VALUES
  ('22222222-0000-0000-0000-000000000001', 'Senior Software Engineer',  NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000002', 'Junior Software Engineer',  NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000003', 'Engineering Manager',       NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000004', 'HR Manager',                NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000005', 'HR Specialist',             NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000006', 'Accountant',                NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000007', 'Chief Accountant',          NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000008', 'Product Manager',           NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000009', 'UX Designer',               NOW(), NOW()),
  ('22222222-0000-0000-0000-000000000010', 'Operations Manager',        NOW(), NOW())
ON CONFLICT (title) DO NOTHING;

-- ─── Users ────────────────────────────────────────────────────────────────────
-- HR Manager       — password: Hr123!
-- Dept Manager     — password: Mgr123!
-- Accountant       — password: Acc123!
-- Employees        — password: Emp123!
INSERT INTO users (id, email, password_hash, role, is_active, must_change_password, created_at, updated_at) VALUES
  ('33333333-0000-0000-0000-000000000001', 'hr.manager@hrms.local',    '$2b$10$7KWVjYfojd63Eji2M/GdgOtpD3W0VVF2WFCiPvM78KF/eERrPDOLG', 'HR_MANAGER',   true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000002', 'hr.specialist@hrms.local', '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'HR_MANAGER',   true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000003', 'eng.manager@hrms.local',   '$2b$10$zuIl5EAu/cmXxcMic6QAfOdwNWZGUwQDt34rJgFw8zsMHqnYl8xwu', 'DEPT_MANAGER', true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000004', 'accountant@hrms.local',    '$2b$10$M3JujSqHNatITCTtDVsUOuBa5CRunW6Qs9Fav3vdLxD5b7HWRtwsW', 'ACCOUNTANT',   true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000005', 'alice.johnson@hrms.local', '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000006', 'bob.smith@hrms.local',     '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000007', 'carol.white@hrms.local',   '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000008', 'david.brown@hrms.local',   '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000009', 'emma.davis@hrms.local',    '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW()),
  ('33333333-0000-0000-0000-000000000010', 'frank.wilson@hrms.local',  '$2b$10$WfwlRGLw70DA1Q3CnwSXwOJXbucbkeZO5SAmdacatZp.qOdXhi43G', 'EMPLOYEE',     true, false, NOW(), NOW())
ON CONFLICT (email) DO NOTHING;

-- ─── Employees ────────────────────────────────────────────────────────────────
-- HR Manager acts as an employee in HR dept (linked to user)
-- Eng Manager acts as an employee in Engineering dept (linked to user)
-- Regular employees in various departments
INSERT INTO employees (
  id, employee_number, user_id,
  first_name, last_name, middle_name,
  date_of_birth, gender, email, phone, address,
  tax_id, passport_number,
  department_id, position_id,
  hire_date, employment_type, salary,
  active, created_at, updated_at
) VALUES
  ('44444444-0000-0000-0000-000000000001', 'EMP-00001', '33333333-0000-0000-0000-000000000001',
   'Helen',  'Roberts',  NULL,  '1985-03-12', 'FEMALE', 'hr.manager@hrms.local',    '+380501112233', 'Kyiv, Khreshchatyk 1',
   '1234567890', 'AB123456', '11111111-0000-0000-0000-000000000002', '22222222-0000-0000-0000-000000000004',
   '2020-01-15', 'FULL_TIME', 85000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000002', 'EMP-00002', '33333333-0000-0000-0000-000000000002',
   'Sophia', 'Green',    NULL,  '1990-07-22', 'FEMALE', 'hr.specialist@hrms.local', '+380502223344', 'Kyiv, Vasylkivska 5',
   '2345678901', 'AB234567', '11111111-0000-0000-0000-000000000002', '22222222-0000-0000-0000-000000000005',
   '2021-03-01', 'FULL_TIME', 65000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000003', 'EMP-00003', '33333333-0000-0000-0000-000000000003',
   'Michael','Turner',   NULL,  '1982-11-05', 'MALE',   'eng.manager@hrms.local',  '+380503334455', 'Kyiv, Lesi Ukrainky 10',
   '3456789012', 'AB345678', '11111111-0000-0000-0000-000000000001', '22222222-0000-0000-0000-000000000003',
   '2019-06-01', 'FULL_TIME', 120000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000004', 'EMP-00004', '33333333-0000-0000-0000-000000000004',
   'Laura',  'Martinez', NULL,  '1988-09-18', 'FEMALE', 'accountant@hrms.local',   '+380504445566', 'Kyiv, Peremohy 15',
   '4567890123', 'AB456789', '11111111-0000-0000-0000-000000000003', '22222222-0000-0000-0000-000000000007',
   '2020-09-15', 'FULL_TIME', 75000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000005', 'EMP-00005', '33333333-0000-0000-0000-000000000005',
   'Alice',  'Johnson',  NULL,  '1994-04-30', 'FEMALE', 'alice.johnson@hrms.local', '+380505556677', 'Kyiv, Holosiivska 20',
   '5678901234', 'AB567890', '11111111-0000-0000-0000-000000000001', '22222222-0000-0000-0000-000000000001',
   '2022-01-10', 'FULL_TIME', 95000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000006', 'EMP-00006', '33333333-0000-0000-0000-000000000006',
   'Bob',    'Smith',    NULL,  '1996-08-14', 'MALE',   'bob.smith@hrms.local',    '+380506667788', 'Kyiv, Obolon 3',
   '6789012345', 'AB678901', '11111111-0000-0000-0000-000000000001', '22222222-0000-0000-0000-000000000002',
   '2023-03-15', 'FULL_TIME', 72000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000007', 'EMP-00007', '33333333-0000-0000-0000-000000000007',
   'Carol',  'White',    NULL,  '1993-12-01', 'FEMALE', 'carol.white@hrms.local',  '+380507778899', 'Kyiv, Podil 7',
   '7890123456', 'AB789012', '11111111-0000-0000-0000-000000000004', '22222222-0000-0000-0000-000000000008',
   '2021-07-01', 'FULL_TIME', 88000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000008', 'EMP-00008', '33333333-0000-0000-0000-000000000008',
   'David',  'Brown',    NULL,  '1991-02-25', 'MALE',   'david.brown@hrms.local',  '+380508889900', 'Kyiv, Pechersk 12',
   '8901234567', 'AB890123', '11111111-0000-0000-0000-000000000004', '22222222-0000-0000-0000-000000000009',
   '2022-11-01', 'FULL_TIME', 78000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000009', 'EMP-00009', '33333333-0000-0000-0000-000000000009',
   'Emma',   'Davis',    NULL,  '1997-06-19', 'FEMALE', 'emma.davis@hrms.local',   '+380509990011', 'Kyiv, Sviatoshyn 9',
   '9012345678', 'AB901234', '11111111-0000-0000-0000-000000000005', '22222222-0000-0000-0000-000000000010',
   '2023-01-20', 'FULL_TIME', 68000, true, NOW(), NOW()),

  ('44444444-0000-0000-0000-000000000010', 'EMP-00010', '33333333-0000-0000-0000-000000000010',
   'Frank',  'Wilson',   NULL,  '1989-10-08', 'MALE',   'frank.wilson@hrms.local', '+380500001122', 'Kyiv, Darnytsia 4',
   '0123456789', 'AB012345', '11111111-0000-0000-0000-000000000003', '22222222-0000-0000-0000-000000000006',
   '2020-05-01', 'FULL_TIME', 62000, true, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- Advance the employee_number_seq so new employees don't collide
SELECT setval('employee_number_seq', 10, true);

-- ─── Leave Balances (2025 & 2026) ─────────────────────────────────────────────
INSERT INTO leave_balances (id, employee_id, year, total_days, used_days)
SELECT
  gen_random_uuid(),
  e.id,
  yr,
  24,
  0
FROM employees e
CROSS JOIN (VALUES (2025), (2026)) AS years(yr)
WHERE e.id IN (
  '44444444-0000-0000-0000-000000000001',
  '44444444-0000-0000-0000-000000000002',
  '44444444-0000-0000-0000-000000000003',
  '44444444-0000-0000-0000-000000000004',
  '44444444-0000-0000-0000-000000000005',
  '44444444-0000-0000-0000-000000000006',
  '44444444-0000-0000-0000-000000000007',
  '44444444-0000-0000-0000-000000000008',
  '44444444-0000-0000-0000-000000000009',
  '44444444-0000-0000-0000-000000000010'
)
ON CONFLICT (employee_id, year) DO NOTHING;
