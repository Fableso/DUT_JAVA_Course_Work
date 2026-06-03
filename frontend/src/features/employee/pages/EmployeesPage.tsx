import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useEmployees } from '../hooks/useEmployees';
import { useAppSelector } from '@/shared/hooks/useAppStore';

export const EmployeesPage: React.FC = () => {
  const [includeInactive, setIncludeInactive] = useState(false);
  const { data: employees, isLoading, isError } = useEmployees(includeInactive);
  const navigate = useNavigate();
  const currentUser = useAppSelector((s) => s.auth.user);
  const isHrOrAdmin = currentUser?.role === 'ADMIN' || currentUser?.role === 'HR_MANAGER';

  if (isLoading) {
    return (
      <div className="flex min-h-[400px] items-center justify-center" aria-busy="true">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-600 border-t-transparent" />
      </div>
    );
  }

  if (isError) {
    return (
      <div role="alert" className="m-8 rounded-lg bg-red-50 border border-red-200 p-6 text-center text-red-700">
        Failed to load employees. Please refresh the page.
      </div>
    );
  }

  return (
    <div className="p-6 md:p-8 max-w-6xl mx-auto">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Employees</h1>
          <p className="mt-1 text-sm text-gray-500">Manage company personnel</p>
          {isHrOrAdmin && (
            <label className="mt-2 inline-flex items-center gap-2 text-sm text-gray-600 cursor-pointer">
              <input
                type="checkbox"
                checked={includeInactive}
                onChange={(e) => setIncludeInactive(e.target.checked)}
                className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                aria-label="Show dismissed employees"
              />
              Show dismissed
            </label>
          )}
        </div>
        <button
          onClick={() => navigate('/employees/new')}
          className="rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2"
          aria-label="Add new employee"
        >
          + New Employee
        </button>
      </div>

      {employees?.length === 0 && (
        <div className="flex flex-col items-center justify-center rounded-xl border-2 border-dashed border-gray-200 py-16 text-center">
          <span className="text-4xl mb-4" aria-hidden="true">👤</span>
          <h2 className="text-lg font-semibold text-gray-900">No employees yet</h2>
          <p className="mt-1 text-sm text-gray-500 max-w-xs">Add the first employee to the system</p>
          <button
            onClick={() => navigate('/employees/new')}
            className="mt-4 rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500"
          >
            Add Employee
          </button>
        </div>
      )}

      {employees && employees.length > 0 && (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-sm" aria-label="Employees table">
            <thead className="bg-gray-50 text-left text-xs font-semibold uppercase tracking-wider text-gray-500">
              <tr>
                <th className="px-6 py-3">Employee #</th>
                <th className="px-6 py-3">Full Name</th>
                <th className="px-6 py-3 hidden md:table-cell">Department</th>
                <th className="px-6 py-3 hidden lg:table-cell">Position</th>
                <th className="px-6 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {employees.map((emp) => (
                <tr
                  key={emp.id}
                  onClick={() => navigate(`/employees/${emp.id}`)}
                  className="hover:bg-gray-50 cursor-pointer transition-colors"
                  role="button"
                  aria-label={`View profile of ${emp.fullName}`}
                  tabIndex={0}
                  onKeyDown={(e) => e.key === 'Enter' && navigate(`/employees/${emp.id}`)}
                >
                  <td className="px-6 py-4 font-mono text-xs text-gray-500">{emp.employeeNumber}</td>
                  <td className="px-6 py-4 font-medium text-gray-900">{emp.fullName}</td>
                  <td className="px-6 py-4 text-gray-500 hidden md:table-cell">{emp.departmentName ?? '—'}</td>
                  <td className="px-6 py-4 text-gray-500 hidden lg:table-cell">{emp.positionTitle ?? '—'}</td>
                  <td className="px-6 py-4">
                    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-medium ${
                      emp.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                    }`}>
                      <span className={`h-1.5 w-1.5 rounded-full ${emp.active ? 'bg-green-500' : 'bg-red-500'}`} aria-hidden="true" />
                      {emp.active ? 'Active' : 'Dismissed'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
