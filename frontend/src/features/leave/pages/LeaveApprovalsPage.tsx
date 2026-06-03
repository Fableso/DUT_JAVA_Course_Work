
import React, { useMemo, useState } from 'react';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import { useApproveByHr, useApproveByManager, usePendingLeaves, useRejectLeave } from '../hooks/useLeave';
import type { LeaveRequest } from '../types/leave.types';

const getErrorMessage = (error: unknown) => {
  if (error && typeof error === 'object' && 'response' in error) {
    const response = (error as { response?: { data?: { detail?: string; errors?: string[] } } }).response;
    if (response?.data?.errors?.length) return response.data.errors.join(', ');
    if (response?.data?.detail) return response.data.detail;
  }
  return 'Не вдалося виконати дію';
};
const formatDate = (value: string) => new Date(value).toLocaleDateString('uk-UA');
const statusLabels: Record<LeaveRequest['status'], string> = { PENDING: 'На погодженні керівника', APPROVED_BY_MANAGER: 'Черга HR', APPROVED: 'Погоджено', REJECTED: 'Відхилено', CANCELLED: 'Скасовано' };

export const LeaveApprovalsPage: React.FC = () => {
  const user = useAppSelector((state) => state.auth.user);
  const role = user?.role;
  const { data: pendingLeaves, isLoading, isError } = usePendingLeaves();
  const approveManagerMutation = useApproveByManager();
  const approveHrMutation = useApproveByHr();
  const rejectMutation = useRejectLeave();
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const [rejectingLeave, setRejectingLeave] = useState<LeaveRequest | null>(null);
  const [rejectionReason, setRejectionReason] = useState('');
  const title = useMemo(() => role === 'DEPT_MANAGER' ? 'Погодження відпусток відділу' : 'Черга погодження відпусток', [role]);

  const handleApproveManager = async (id: string) => {
    try { await approveManagerMutation.mutateAsync(id); setFeedback({ type: 'success', message: 'Заявку передано в HR-чергу' }); }
    catch (error) { setFeedback({ type: 'error', message: getErrorMessage(error) }); }
  };
  const handleApproveHr = async (id: string) => {
    try { await approveHrMutation.mutateAsync(id); setFeedback({ type: 'success', message: 'Заявку фінально погоджено' }); }
    catch (error) { setFeedback({ type: 'error', message: getErrorMessage(error) }); }
  };
  const handleReject = async () => {
    if (!rejectingLeave || !rejectionReason.trim()) return;
    try { await rejectMutation.mutateAsync({ id: rejectingLeave.id, reason: rejectionReason.trim() }); setFeedback({ type: 'success', message: 'Заявку відхилено' }); setRejectingLeave(null); setRejectionReason(''); }
    catch (error) { setFeedback({ type: 'error', message: getErrorMessage(error) }); }
  };

  return (
    <div className="mx-auto max-w-7xl p-6 md:p-8">
      <div className="mb-6"><h1 className="text-2xl font-bold text-gray-900">{title}</h1><p className="mt-1 text-sm text-gray-500">Керівник бачить лише заявки свого підрозділу, HR — усі заявки в черзі погодження.</p></div>
      {feedback && <div role="alert" className={`mb-4 rounded-lg border px-4 py-3 text-sm ${feedback.type === 'success' ? 'border-green-200 bg-green-50 text-green-700' : 'border-red-200 bg-red-50 text-red-700'}`}>{feedback.message}</div>}
      <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm"><div className="overflow-x-auto"><table className="min-w-full divide-y divide-gray-200 text-sm"><thead className="bg-gray-50"><tr><th className="px-4 py-3 text-left font-semibold text-gray-600">Працівник</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Підрозділ</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Тип</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Період</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Днів</th><th className="px-4 py-3 text-left font-semibold text-gray-600">Статус</th><th className="px-4 py-3 text-right font-semibold text-gray-600">Дії</th></tr></thead><tbody className="divide-y divide-gray-200 bg-white">{isLoading ? <tr><td className="px-4 py-6 text-gray-500" colSpan={7}>Завантаження...</td></tr> : isError ? <tr><td className="px-4 py-6 text-red-600" colSpan={7}>Не вдалося завантажити заявки на погодження.</td></tr> : !pendingLeaves?.length ? <tr><td className="px-4 py-6 text-gray-500" colSpan={7}>Наразі немає заявок у черзі погодження.</td></tr> : pendingLeaves.map((leave) => { const canApproveManager = leave.status === 'PENDING' && role !== 'EMPLOYEE' && role !== 'ACCOUNTANT'; const canApproveHr = leave.status === 'APPROVED_BY_MANAGER' && (role === 'HR_MANAGER' || role === 'ADMIN'); const canReject = (leave.status === 'PENDING' && (role === 'DEPT_MANAGER' || role === 'HR_MANAGER' || role === 'ADMIN')) || (leave.status === 'APPROVED_BY_MANAGER' && (role === 'HR_MANAGER' || role === 'ADMIN')); return <tr key={leave.id}><td className="px-4 py-4 font-medium text-gray-900">{leave.employeeFullName}</td><td className="px-4 py-4 text-gray-600">{leave.departmentName ?? '—'}</td><td className="px-4 py-4 text-gray-600">{leave.type === 'VACATION' ? 'Відпустка' : 'Лікарняний'}</td><td className="px-4 py-4 text-gray-600">{formatDate(leave.startDate)} — {formatDate(leave.endDate)}</td><td className="px-4 py-4 text-gray-600">{leave.daysCount}</td><td className="px-4 py-4 text-gray-600">{statusLabels[leave.status]}</td><td className="px-4 py-4"><div className="flex flex-wrap justify-end gap-2">{canApproveManager && <button type="button" onClick={() => void handleApproveManager(leave.id)} className="rounded-lg bg-blue-600 px-3 py-2 text-xs font-semibold text-white hover:bg-blue-700">Погодити 1 етап</button>}{canApproveHr && <button type="button" onClick={() => void handleApproveHr(leave.id)} className="rounded-lg bg-green-600 px-3 py-2 text-xs font-semibold text-white hover:bg-green-700">Фінально погодити</button>}{canReject && <button type="button" onClick={() => { setRejectingLeave(leave); setRejectionReason(leave.rejectionReason ?? ''); }} className="rounded-lg border border-red-200 px-3 py-2 text-xs font-semibold text-red-600 hover:bg-red-50">Відхилити</button>}</div></td></tr>; })}</tbody></table></div></div>
      {rejectingLeave && <div className="fixed inset-0 z-40 flex items-center justify-center bg-gray-950/40 p-4"><div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl"><div className="mb-4 flex items-start justify-between gap-4"><div><h2 className="text-xl font-semibold text-gray-900">Відхилення заявки</h2><p className="mt-1 text-sm text-gray-500">Причина є обов'язковою та буде показана працівнику.</p></div><button type="button" className="text-sm text-gray-500 hover:text-gray-700" onClick={() => setRejectingLeave(null)} aria-label="Закрити вікно відхилення">✕</button></div><div className="mb-4 rounded-xl bg-gray-50 p-4 text-sm text-gray-700"><p className="font-medium text-gray-900">{rejectingLeave.employeeFullName}</p><p className="mt-1">{formatDate(rejectingLeave.startDate)} — {formatDate(rejectingLeave.endDate)}</p></div><label htmlFor="rejection-reason" className="mb-1 block text-sm font-medium text-gray-700">Причина відхилення</label><textarea id="rejection-reason" value={rejectionReason} onChange={(event) => setRejectionReason(event.target.value)} rows={4} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" />{!rejectionReason.trim() && <p className="mt-1 text-sm text-amber-600">Вкажіть причину, щоб продовжити.</p>}<div className="mt-5 flex justify-end gap-3"><button type="button" onClick={() => setRejectingLeave(null)} className="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50">Скасувати</button><button type="button" onClick={() => void handleReject()} disabled={!rejectionReason.trim() || rejectMutation.isPending} className="rounded-lg bg-red-600 px-4 py-2 text-sm font-semibold text-white hover:bg-red-700 disabled:cursor-not-allowed disabled:bg-red-300">Відхилити заявку</button></div></div></div>}
    </div>
  );
};
