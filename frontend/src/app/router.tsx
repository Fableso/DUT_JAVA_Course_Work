import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { LoginPage } from '@/features/auth/pages/LoginPage';
import { MyProfilePage } from '@/features/auth/pages/MyProfilePage';
import { UserManagementPage } from '@/features/auth/pages/UserManagementPage';
import { DashboardPage } from '@/features/dashboard/pages/DashboardPage';
import { DepartmentsPage } from '@/features/employee/pages/DepartmentsPage';
import { EmployeeProfilePage } from '@/features/employee/pages/EmployeeProfilePage';
import { EmployeesPage } from '@/features/employee/pages/EmployeesPage';
import { NewEmployeePage } from '@/features/employee/pages/NewEmployeePage';
import { PositionsPage } from '@/features/employee/pages/PositionsPage';
import { LeaveApprovalsPage } from '@/features/leave/pages/LeaveApprovalsPage';
import { LeaveBalancePage } from '@/features/leave/pages/LeaveBalancePage';
import { LeaveCalendarPage } from '@/features/leave/pages/LeaveCalendarPage';
import { MyLeavesPage } from '@/features/leave/pages/MyLeavesPage';
import { EmployeePayslipsPage } from '@/features/payroll/pages/EmployeePayslipsPage';
import { MyPayslipsPage } from '@/features/payroll/pages/MyPayslipsPage';
import PayrollCalculationPage from '@/features/payroll/pages/PayrollCalculationPage';
import { SalaryManagementPage } from '@/features/payroll/pages/SalaryManagementPage';
import { EmployeeMetricsPage } from '@/features/performance/pages/EmployeeMetricsPage';
import { EvaluationCyclesPage } from '@/features/performance/pages/EvaluationCyclesPage';
import { PerformanceRatingsPage } from '@/features/performance/pages/PerformanceRatingsPage';
import { PerformanceReportPage } from '@/features/performance/pages/PerformanceReportPage';
import { AppLayout } from '@/shared/components/AppLayout';
import { ProtectedRoute } from './ProtectedRoute';

const Forbidden = () => (
  <div className="flex min-h-screen items-center justify-center text-center">
    <div>
      <h1 className="text-3xl font-bold text-gray-900">403</h1>
      <p className="mt-2 text-gray-500">Access denied</p>
    </div>
  </div>
);

export const AppRouter: React.FC = () => (
  <BrowserRouter>
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/forbidden" element={<Forbidden />} />

      <Route element={<AppLayout />}>
        <Route element={<ProtectedRoute />}>
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/my-profile" element={<MyProfilePage />} />
          <Route path="/my-payslips" element={<MyPayslipsPage />} />
          <Route path="/my-leaves" element={<MyLeavesPage />} />
          <Route path="/performance/ratings" element={<PerformanceRatingsPage />} />

          <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'HR_MANAGER']} />}>
            <Route path="/departments" element={<DepartmentsPage />} />
            <Route path="/positions" element={<PositionsPage />} />
            <Route path="/employees" element={<EmployeesPage />} />
            <Route path="/employees/new" element={<NewEmployeePage />} />
            <Route path="/employees/:id" element={<EmployeeProfilePage />} />
            <Route path="/leave/balances" element={<LeaveBalancePage />} />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
            <Route path="/users" element={<UserManagementPage />} />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'HR_MANAGER', 'ACCOUNTANT']} />}>
            <Route path="/payroll/salary" element={<SalaryManagementPage />} />
            <Route path="/payroll/calculations" element={<PayrollCalculationPage />} />
            <Route path="/payroll/employees/:employeeId/payslips" element={<EmployeePayslipsPage />} />
          </Route>

          <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER']} />}>
            <Route path="/leave/approvals" element={<LeaveApprovalsPage />} />
            <Route path="/leave/calendar" element={<LeaveCalendarPage />} />
            <Route path="/performance/cycles" element={<EvaluationCyclesPage />} />
            <Route path="/performance/metrics" element={<EmployeeMetricsPage />} />
            <Route path="/performance/report" element={<PerformanceReportPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  </BrowserRouter>
);
