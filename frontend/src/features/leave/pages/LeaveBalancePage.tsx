
import React, { useMemo, useState } from 'react';
import { useEmployees } from '@/features/employee/hooks/useEmployees';
import type { Employee } from '@/features/employee/types/employee.types';
import { useAccrueForYear, useAdjustBalance, useEmployeeBalance } from '../hooks/useLeave';

const getErrorMessage = (error: unknown) => {
  if (error && typeof error === 'object' && 'response' in error) {
    const response = (error as { response?: { data?: { detail?: string; errors?: string[] } } }).response;
    if (response?.data?.errors?.length) return response.data.errors.join(', ');
    if (response?.data?.detail) return response.data.detail;
  }
  return 'Не вдалося виконати дію';
};

const BalanceRow: React.FC<{ employee: Employee; year: number; onAdjust: (employee: Employee) => void }> = ({ employee, year, onAdjust }) => {
  const { data: balance, isLoading } = useEmployeeBalance(employee.id, year);
  return <tr><td className="px-4 py-4 font-medium text-gray-900">{employee.fullName}</td><td className="px-4 py-4 text-gray-600">{employee.departmentName ?? '—'}</td><td className="px-4 py-4 text-gray-600">{isLoading ? '...' : balance?.totalDays ?? '—'}</td><td className="px-4 py-4 text-gray-600">{isLoading ? '...' : balance?.usedDays ?? '—'}</td><td className="px-4 py-4 text-gray-600">{isLoading ? '...' : balance?.remainingDays ?? '—'}</td><td className="px-4 py-4 text-right"><button type="button" onClick={() => onAdjust(employee)} className="rounded-lg border border-primary-200 px-3 py-2 text-xs font-semibold text-primary-700 hover:bg-primary-50">Скоригувати</button></td></tr>;
};

export const LeaveBalancePage: React.FC = () => {
  const [year, setYear] = useState(new Date().getFullYear());
  const [selectedEmployee, setSelectedEmployee] = useState<Employee | null>(null);
  const [delta, setDelta] = useState('');
  const [reason, setReason] = useState('');
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const { data: employees, isLoading, isError } = useEmployees(true);
  const adjustBalanceMutation = useAdjustBalance();
  const accrueMutation = useAccrueForYear();
  const activeEmployees = useMemo(() => (employees ?? []).filter((employee) => employee.active), [employees]);

  const handleAdjust = async () => {
    if (!selectedEmployee) return;
    try {
      await adjustBalanceMutation.mutateAsync({ employeeId: selectedEmployee.id, request: { delta: Number(delta), reason }, year });
      setFeedback({ type: 'success', message: 'Баланс оновлено' });
      setSelectedEmployee(null);
      setDelta('');
      setReason('');
    } catch (error) {
      setFeedback({ type: 'error', message: getErrorMessage(error) });
    }
  };

  const handleAccrual = async () => {
    try { await accrueMutation.mutateAsync(year); setFeedback({ type: 'success', message: `Річне нарахування для ${year} року виконано` }); }
    catch (error) { setFeedback({ type: 'error', message: getErrorMessage(error) }); }
  };

  return (
    <div className="mx-auto max-w-7xl p-6 md:p-8">
      <div className="mb-6 flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between"><div><h1 className="text-2xl font-bold text-gray-900">Баланс відпусток</h1><p className="mt-1 text-sm text-gray-500">Перегляд залишків, ручне коригування з обов'язковою причиною та річне нарахування для всіх активних працівників.</p></div><div className="flex flex-col gap-3 sm:flex-row sm:items-center"><label className="text-sm font-medium text-gray-700" htmlFor="balance-year">Рік</label><input id="balance-year" type="number" value={year} onChange={(event) => setYear(Number(event.target.value))} className="w-32 rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" /><button type="button" onClick={() => void handleAccrual()} className="rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white hover:bg-primary-700">Річне нарахування +24</button></div></div>
      {feedback && <div role="alert" className={`mb-4 rounded-lg border px-4 py-3 text-sm ${feedback.type === 'success' ? 'border-green-200 bg-green-50 text-green-700' : 'border-red-200 bg-red-50 text-red-700'}`}>{feedback.message}</div>}
      <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm"><div className="overflow-x-auto"><table className="min-w-full divide-y divide-gray-200 text-sm"><thead className="bg-gray-50"><tr><th className="px-4 py-3 text-left font-semibold text-gray-600">Працівник</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Підрозділ</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Всього днів</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Використано</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Залишок</th><th className="px-4 py-3 text-right font-semibold text-gray-600">Дія</th></tr></thead><tbody className="divide-y divide-gray-200 bg-white">{isLoading ? <tr><td className="px-4 py-6 text-gray-500" colSpan={6}>Завантаження...</td></tr> : isError ? <tr><td className="px-4 py-6 text-red-600" colSpan={6}>Не вдалося завантажити працівників.</td></tr> : !activeEmployees.length ? <tr><td className="px-4 py-6 text-gray-500" colSpan={6}>Активних працівників не знайдено.</td></tr> : activeEmployees.map((employee) => <BalanceRow key={employee.id} employee={employee} year={year} onAdjust={setSelectedEmployee} />)}</tbody></table></div></div>
      {selectedEmployee && <div className="fixed inset-0 z-40 flex items-center justify-center bg-gray-950/40 p-4"><div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl"><div className="mb-4 flex items-start justify-between gap-4"><div><h2 className="text-xl font-semibold text-gray-900">Коригування балансу</h2><p className="mt-1 text-sm text-gray-500">{selectedEmployee.fullName} · {year} рік</p></div><button type="button" onClick={() => setSelectedEmployee(null)} className="text-sm text-gray-500 hover:text-gray-700" aria-label="Закрити модальне вікно коригування">✕</button></div><div className="space-y-4"><div><label htmlFor="delta" className="mb-1 block text-sm font-medium text-gray-700">Зміна балансу (може бути від'ємною)</label><input id="delta" type="number" value={delta} onChange={(event) => setDelta(event.target.value)} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" /></div><div><label htmlFor="reason" className="mb-1 block text-sm font-medium text-gray-700">Причина</label><textarea id="reason" rows={4} value={reason} onChange={(event) => setReason(event.target.value)} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" /></div></div><div className="mt-5 flex justify-end gap-3"><button type="button" onClick={() => setSelectedEmployee(null)} className="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50">Скасувати</button><button type="button" onClick={() => void handleAdjust()} disabled={!reason.trim() || !delta || adjustBalanceMutation.isPending} className="rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white hover:bg-primary-700 disabled:cursor-not-allowed disabled:bg-primary-300">Зберегти зміну</button></div></div></div>}
    </div>
  );
};
