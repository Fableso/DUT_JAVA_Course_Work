import React, { useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { fetchEmployees } from '@/features/employee/api/employeesApi';
import { fetchDepartments } from '@/features/employee/api/departmentsApi';
import { fetchPendingLeaves } from '@/features/leave/api/leaveApi';
import { fetchCalculations } from '@/features/payroll/api/payrollCalculationApi';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import type { Role } from '@/features/auth/types/auth.types';

interface QuickLink {
  label: string;
  description: string;
  to: string;
}

interface StatCardProps {
  title: string;
  icon: string;
  value: string | number;
  accentClassName: string;
}

const QUICK_LINKS: Record<Role, QuickLink[]> = {
  ADMIN: [
    { label: 'Manage employees', description: 'Review the full employee directory.', to: '/employees' },
    { label: 'Approve leaves', description: 'Handle pending leave requests.', to: '/leave/approvals' },
    { label: 'Run payroll', description: 'Check the latest payroll calculations.', to: '/payroll/calculations' },
    { label: 'Manage users', description: 'Create and update system users.', to: '/users' },
  ],
  HR_MANAGER: [
    { label: 'Employees', description: 'Update employee and department records.', to: '/employees' },
    { label: 'Leave approvals', description: 'Process time-off requests.', to: '/leave/approvals' },
    { label: 'Payroll runs', description: 'Review payroll calculations.', to: '/payroll/calculations' },
    { label: 'Performance report', description: 'Track review outcomes.', to: '/performance/report' },
  ],
  EMPLOYEE: [
    { label: 'My profile', description: 'Review your account details.', to: '/my-profile' },
    { label: 'My leaves', description: 'Submit or manage leave requests.', to: '/my-leaves' },
    { label: 'My payslips', description: 'View your payroll history.', to: '/my-payslips' },
    { label: 'My ratings', description: 'See your latest performance results.', to: '/performance/ratings' },
  ],
  DEPT_MANAGER: [
    { label: 'Leave approvals', description: 'Approve requests from your team.', to: '/leave/approvals' },
    { label: 'Leave calendar', description: 'View upcoming absences.', to: '/leave/calendar' },
    { label: 'Employee metrics', description: 'Track department performance.', to: '/performance/metrics' },
    { label: 'Performance report', description: 'Review evaluation results.', to: '/performance/report' },
  ],
  ACCOUNTANT: [
    { label: 'Salary records', description: 'Review employee salary data.', to: '/payroll/salary' },
    { label: 'Payroll runs', description: 'Open the latest payroll batches.', to: '/payroll/calculations' },
    { label: 'My payslips', description: 'View your own payslips.', to: '/my-payslips' },
    { label: 'My profile', description: 'Update your account settings.', to: '/my-profile' },
  ],
};

function formatEmailName(email: string): string {
  return email
    .split('@')[0]
    .split(/[._-]+/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ');
}

function DashboardStatCard({ title, icon, value, accentClassName }: StatCardProps) {
  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm">
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className="text-sm font-medium text-gray-500">{title}</p>
          <p className="mt-3 text-3xl font-bold text-gray-900">{value}</p>
        </div>
        <div className={["flex h-12 w-12 items-center justify-center rounded-2xl text-2xl", accentClassName].join(' ')}>
          <span aria-hidden="true">{icon}</span>
        </div>
      </div>
    </div>
  );
}

function DashboardCardSkeleton() {
  return (
    <div className="animate-pulse rounded-2xl border border-gray-200 bg-white p-5 shadow-sm">
      <div className="h-4 w-32 rounded bg-gray-200" />
      <div className="mt-4 h-10 w-20 rounded bg-gray-200" />
    </div>
  );
}

export const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const user = useAppSelector((state) => state.auth.user);

  const canSeePeopleStats = user?.role === 'ADMIN' || user?.role === 'HR_MANAGER';
  const canSeeLeaveStats = user?.role === 'ADMIN' || user?.role === 'HR_MANAGER' || user?.role === 'DEPT_MANAGER';
  const canSeePayrollStats = user?.role === 'ADMIN' || user?.role === 'HR_MANAGER' || user?.role === 'ACCOUNTANT';

  const employeesQuery = useQuery({
    queryKey: ['dashboard', 'employees'],
    queryFn: () => fetchEmployees(false),
    enabled: canSeePeopleStats,
    retry: 0,
  });

  const departmentsQuery = useQuery({
    queryKey: ['dashboard', 'departments'],
    queryFn: fetchDepartments,
    enabled: canSeePeopleStats,
    retry: 0,
  });

  const pendingLeavesQuery = useQuery({
    queryKey: ['dashboard', 'pending-leaves'],
    queryFn: fetchPendingLeaves,
    enabled: canSeeLeaveStats,
    retry: 0,
  });

  const payrollRunsQuery = useQuery({
    queryKey: ['dashboard', 'payroll-runs'],
    queryFn: fetchCalculations,
    enabled: canSeePayrollStats,
    retry: 0,
  });

  const quickLinks = useMemo(() => (user ? QUICK_LINKS[user.role] : []), [user]);
  const displayName = useMemo(() => (user ? formatEmailName(user.email) : 'there'), [user]);

  const statCards = [
    canSeePeopleStats
      ? employeesQuery.isError
        ? null
        : employeesQuery.isLoading
          ? <DashboardCardSkeleton key="employees" />
          : (
            <DashboardStatCard
              key="employees"
              title="Active Employees"
              icon="👥"
              value={(employeesQuery.data ?? []).filter((employee) => employee.active).length}
              accentClassName="bg-primary-50 text-primary-700"
            />
          )
      : null,
    canSeePeopleStats
      ? departmentsQuery.isError
        ? null
        : departmentsQuery.isLoading
          ? <DashboardCardSkeleton key="departments" />
          : (
            <DashboardStatCard
              key="departments"
              title="Departments"
              icon="🏢"
              value={departmentsQuery.data?.length ?? 0}
              accentClassName="bg-sky-50 text-sky-700"
            />
          )
      : null,
    canSeeLeaveStats
      ? pendingLeavesQuery.isError
        ? null
        : pendingLeavesQuery.isLoading
          ? <DashboardCardSkeleton key="pending-leaves" />
          : (
            <DashboardStatCard
              key="pending-leaves"
              title="Pending Leave Requests"
              icon="⏳"
              value={pendingLeavesQuery.data?.length ?? 0}
              accentClassName="bg-amber-50 text-amber-700"
            />
          )
      : null,
    canSeePayrollStats
      ? payrollRunsQuery.isError
        ? null
        : payrollRunsQuery.isLoading
          ? <DashboardCardSkeleton key="payroll-runs" />
          : (
            <DashboardStatCard
              key="payroll-runs"
              title="Payroll Runs"
              icon="📋"
              value={payrollRunsQuery.data?.length ?? 0}
              accentClassName="bg-emerald-50 text-emerald-700"
            />
          )
      : null,
  ].filter((card): card is JSX.Element => card !== null);

  return (
    <div className="p-6 md:p-8">
      <div className="mx-auto max-w-7xl space-y-6">
        <section className="rounded-3xl bg-gradient-to-r from-primary-700 via-primary-600 to-primary-500 p-6 text-white shadow-lg md:p-8">
          <p className="text-sm font-medium text-primary-100">Welcome back</p>
          <h1 className="mt-2 text-3xl font-bold tracking-tight">Hello, {displayName}</h1>
          <p className="mt-3 max-w-2xl text-sm text-primary-50 md:text-base">
            Keep track of people operations, payroll activity, and your most important HR tasks from one place.
          </p>
        </section>

        {user?.role === 'EMPLOYEE' ? (
          <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
            <div className="flex items-start gap-4">
              <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-primary-50 text-3xl text-primary-700">
                👋
              </div>
              <div>
                <h2 className="text-xl font-semibold text-gray-900">Your self-service hub is ready</h2>
                <p className="mt-2 text-sm text-gray-600">
                  Use the quick links below to review your profile, request leave, and keep up with payslips and performance ratings.
                </p>
              </div>
            </div>
          </section>
        ) : statCards.length > 0 ? (
          <section className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">{statCards}</section>
        ) : null}

        <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
          <div className="flex flex-col gap-2 md:flex-row md:items-end md:justify-between">
            <div>
              <h2 className="text-xl font-semibold text-gray-900">Quick Links</h2>
              <p className="text-sm text-gray-500">Jump straight to the most common actions for your role.</p>
            </div>
          </div>

          <div className="mt-5 grid gap-4 md:grid-cols-2 xl:grid-cols-4">
            {quickLinks.map((link) => (
              <button
                key={link.to}
                type="button"
                onClick={() => navigate(link.to)}
                className="rounded-2xl border border-gray-200 bg-gray-50 p-5 text-left transition-colors hover:border-primary-200 hover:bg-primary-50 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2"
              >
                <p className="text-base font-semibold text-gray-900">{link.label}</p>
                <p className="mt-2 text-sm text-gray-600">{link.description}</p>
              </button>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
};
