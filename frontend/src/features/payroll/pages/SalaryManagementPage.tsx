import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useEmployees } from '@/features/employee/hooks/useEmployees';
import { useSalary, useSetSalary } from '../hooks/useSalary';
import type { Employee } from '@/features/employee/types/employee.types';

const setSalarySchema = z.object({
  amount: z.coerce.number().positive('Amount must be greater than 0'),
  effectiveDate: z.string().optional(),
});

type SetSalaryValues = z.infer<typeof setSalarySchema>;

interface SetSalaryModalProps {
  employee: Employee;
  onClose: () => void;
}

const SetSalaryModal: React.FC<SetSalaryModalProps> = ({ employee, onClose }) => {
  const setSalary = useSetSalary(employee.id);
  const [toast, setToast] = useState<{ msg: string; type: 'success' | 'error' } | null>(null);

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<SetSalaryValues>({
    resolver: zodResolver(setSalarySchema),
  });

  const onSubmit = async (values: SetSalaryValues) => {
    try {
      await setSalary.mutateAsync({
        amount: values.amount,
        effectiveDate: values.effectiveDate || undefined,
      });
      setToast({ msg: 'Salary updated successfully', type: 'success' });
      setTimeout(onClose, 1200);
    } catch {
      setToast({ msg: 'Failed to set salary', type: 'error' });
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="bg-white rounded-xl shadow-xl w-full max-w-md p-6">
        <div className="flex justify-between items-center mb-4">
          <h2 className="text-lg font-semibold">Set Salary — {employee.fullName}</h2>
          <button onClick={onClose} aria-label="Close modal" className="text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
        </div>

        {toast && (
          <div className={`mb-4 rounded-lg px-4 py-2 text-sm ${toast.type === 'success' ? 'bg-green-50 text-green-700' : 'bg-red-50 text-red-700'}`}
            role="alert">
            {toast.msg}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
          <div>
            <label htmlFor="amount" className="block text-sm font-medium text-gray-700 mb-1">
              Amount ($) <span className="text-red-500">*</span>
            </label>
            <input
              id="amount"
              type="number"
              step="0.01"
              min="0.01"
              {...register('amount')}
              className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              aria-describedby={errors.amount ? 'amount-error' : undefined}
            />
            {errors.amount && (
              <p id="amount-error" role="alert" className="mt-1 text-xs text-red-600">{errors.amount.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="effectiveDate" className="block text-sm font-medium text-gray-700 mb-1">
              Effective Date <span className="text-gray-400 text-xs">(optional — defaults to 1st of next month)</span>
            </label>
            <input
              id="effectiveDate"
              type="date"
              {...register('effectiveDate')}
              className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <button type="button" onClick={onClose}
              className="px-4 py-2 text-sm rounded-lg border border-gray-300 text-gray-700 hover:bg-gray-50">
              Cancel
            </button>
            <button type="submit" disabled={isSubmitting}
              className="px-4 py-2 text-sm rounded-lg bg-blue-600 text-white hover:bg-blue-700 disabled:opacity-50">
              {isSubmitting ? 'Saving…' : 'Save Salary'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface SalaryRowProps {
  employee: Employee;
}

const SalaryRow: React.FC<SalaryRowProps> = ({ employee }) => {
  const { data: salaryData } = useSalary(employee.id);
  const [modalOpen, setModalOpen] = useState(false);

  const displayAmount = salaryData?.currentAmount != null
    ? `$${salaryData.currentAmount.toLocaleString('en-US', { minimumFractionDigits: 2 })}`
    : 'Not set';

  return (
    <>
      <tr className="border-b hover:bg-gray-50">
        <td className="px-4 py-3 text-sm font-medium text-gray-900">{employee.fullName}</td>
        <td className="px-4 py-3 text-sm text-gray-500">{employee.employeeNumber}</td>
        <td className="px-4 py-3 text-sm text-gray-900">{displayAmount}</td>
        <td className="px-4 py-3 text-sm">
          <span className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${employee.active ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'}`}>
            {employee.active ? 'Active' : 'Inactive'}
          </span>
        </td>
        <td className="px-4 py-3 text-right">
          <button
            onClick={() => setModalOpen(true)}
            disabled={!employee.active}
            aria-label={`Set salary for ${employee.fullName}`}
            className="text-sm text-blue-600 hover:text-blue-800 disabled:opacity-40 disabled:cursor-not-allowed"
            title={!employee.active ? 'Inactive employee' : undefined}
          >
            Set Salary
          </button>
        </td>
      </tr>
      {modalOpen && (
        <SetSalaryModal employee={employee} onClose={() => setModalOpen(false)} />
      )}
    </>
  );
};

export const SalaryManagementPage: React.FC = () => {
  const [search, setSearch] = useState('');
  const { data: employees, isLoading, isError } = useEmployees(true);

  const filtered = (employees ?? []).filter((e) =>
    e.fullName.toLowerCase().includes(search.toLowerCase()) ||
    e.employeeNumber.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-5xl mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">Salary Management</h1>

        <div className="mb-4">
          <input
            type="search"
            placeholder="Search employees…"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            aria-label="Search employees"
            className="w-full max-w-sm border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div className="bg-white rounded-xl shadow-sm overflow-hidden">
          {isLoading && (
            <div className="flex items-center justify-center h-40 text-gray-400">Loading…</div>
          )}
          {isError && (
            <div className="flex items-center justify-center h-40 text-red-500" role="alert">
              Failed to load employees
            </div>
          )}
          {!isLoading && !isError && (
            <table className="min-w-full">
              <thead>
                <tr className="border-b bg-gray-50">
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wide">Name</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wide">Number</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wide">Current Salary</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wide">Status</th>
                  <th className="px-4 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wide">Action</th>
                </tr>
              </thead>
              <tbody>
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="px-4 py-8 text-center text-gray-400">No employees found</td>
                  </tr>
                ) : (
                  filtered.map((emp) => <SalaryRow key={emp.id} employee={emp} />)
                )}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
};
