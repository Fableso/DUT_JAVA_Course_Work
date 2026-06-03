
import React, { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useCancelLeave, useMyBalance, useMyLeaves, useSubmitLeave } from '../hooks/useLeave';
import type { LeaveRequest, LeaveType } from '../types/leave.types';

const leaveSchema = z.object({
  type: z.enum(['VACATION', 'SICK_LEAVE']),
  startDate: z.string().min(1, 'Оберіть дату початку'),
  endDate: z.string().min(1, 'Оберіть дату завершення'),
}).refine((values) => new Date(values.startDate) <= new Date(values.endDate), {
  message: 'Дата завершення не може бути раніше дати початку',
  path: ['endDate'],
});

type LeaveFormValues = z.infer<typeof leaveSchema>;
const typeLabels: Record<LeaveType, string> = { VACATION: 'Відпустка', SICK_LEAVE: 'Лікарняний' };
const statusLabels: Record<LeaveRequest['status'], string> = { PENDING: 'На погодженні', APPROVED_BY_MANAGER: 'Погоджено керівником', APPROVED: 'Погоджено', REJECTED: 'Відхилено', CANCELLED: 'Скасовано' };
const statusStyles: Record<LeaveRequest['status'], string> = { PENDING: 'bg-amber-100 text-amber-800', APPROVED_BY_MANAGER: 'bg-blue-100 text-blue-800', APPROVED: 'bg-green-100 text-green-800', REJECTED: 'bg-red-100 text-red-800', CANCELLED: 'bg-gray-100 text-gray-700' };
const getErrorMessage = (error: unknown) => {
  if (error && typeof error === 'object' && 'response' in error) {
    const response = (error as { response?: { data?: { detail?: string; errors?: string[] } } }).response;
    if (response?.data?.errors?.length) return response.data.errors.join(', ');
    if (response?.data?.detail) return response.data.detail;
  }
  return 'Не вдалося виконати дію';
};
const formatDate = (value: string) => new Date(value).toLocaleDateString('uk-UA');
function calculateDays(type: LeaveType, startDate: string, endDate: string) {
  if (!startDate || !endDate) return 0;
  const start = new Date(`${startDate}T00:00:00`);
  const end = new Date(`${endDate}T00:00:00`);
  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime()) || start > end) return 0;
  if (type === 'SICK_LEAVE') return Math.floor((end.getTime() - start.getTime()) / 86400000) + 1;
  let count = 0;
  const cursor = new Date(start);
  while (cursor <= end) {
    const day = cursor.getDay();
    if (day !== 0 && day !== 6) count += 1;
    cursor.setDate(cursor.getDate() + 1);
  }
  return count;
}

export const MyLeavesPage: React.FC = () => {
  const currentYear = new Date().getFullYear();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const { data: leaves, isLoading, isError } = useMyLeaves();
  const { data: balance } = useMyBalance(currentYear);
  const submitLeaveMutation = useSubmitLeave();
  const cancelLeaveMutation = useCancelLeave();
  const form = useForm<LeaveFormValues>({ resolver: zodResolver(leaveSchema), defaultValues: { type: 'VACATION', startDate: '', endDate: '' } });
  const selectedType = form.watch('type');
  const startDate = form.watch('startDate');
  const endDate = form.watch('endDate');
  const requestedDays = useMemo(() => calculateDays(selectedType, startDate, endDate), [selectedType, startDate, endDate]);
  const warning = selectedType === 'VACATION' && balance && requestedDays > balance.remainingDays ? `Увага: запитано ${requestedDays} дн., а залишок становить ${balance.remainingDays} дн. Подання все одно дозволено.` : null;

  const onSubmit = form.handleSubmit(async (values) => {
    try {
      await submitLeaveMutation.mutateAsync(values);
      form.reset({ type: 'VACATION', startDate: '', endDate: '' });
      setIsModalOpen(false);
      setFeedback({ type: 'success', message: 'Заявку успішно подано' });
    } catch (error) {
      setFeedback({ type: 'error', message: getErrorMessage(error) });
    }
  });

  const handleCancel = async (id: string) => {
    try {
      await cancelLeaveMutation.mutateAsync(id);
      setFeedback({ type: 'success', message: 'Заявку скасовано' });
    } catch (error) {
      setFeedback({ type: 'error', message: getErrorMessage(error) });
    }
  };

  return (
    <div className="mx-auto max-w-6xl p-6 md:p-8">
      <div className="mb-6 flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Мої відпустки</h1>
          <p className="mt-1 text-sm text-gray-500">Подання, перегляд та скасування власних заявок на відпустку.</p>
        </div>
        <button type="button" onClick={() => setIsModalOpen(true)} className="rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white shadow hover:bg-primary-700">Подати заявку</button>
      </div>

      {feedback && <div role="alert" className={`mb-4 rounded-lg border px-4 py-3 text-sm ${feedback.type === 'success' ? 'border-green-200 bg-green-50 text-green-700' : 'border-red-200 bg-red-50 text-red-700'}`}>{feedback.message}</div>}

      <div className="mb-6 grid gap-4 md:grid-cols-3">
        <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm"><p className="text-sm text-gray-500">Баланс на {currentYear} рік</p><p className="mt-3 text-3xl font-bold text-gray-900">{balance?.remainingDays ?? '—'}</p><p className="mt-1 text-sm text-gray-500">дн. доступно з {balance?.totalDays ?? '—'} дн.</p></div>
        <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm"><p className="text-sm text-gray-500">Використано</p><p className="mt-3 text-3xl font-bold text-gray-900">{balance?.usedDays ?? '—'}</p><p className="mt-1 text-sm text-gray-500">лише після фінального погодження HR</p></div>
        <div className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm"><p className="text-sm text-gray-500">Правила</p><p className="mt-3 text-sm text-gray-700">Відпустка рахується у робочих днях, лікарняний — у календарних. Лікарняний можна подати заднім числом до 5 днів.</p></div>
      </div>

      <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
        <div className="border-b border-gray-200 px-5 py-4"><h2 className="text-lg font-semibold text-gray-900">Історія заявок</h2></div>
        {isLoading ? <div className="p-6 text-sm text-gray-500">Завантаження...</div> : isError ? <div className="p-6 text-sm text-red-600">Не вдалося завантажити список заявок.</div> : !leaves?.length ? <div className="p-6 text-sm text-gray-500">Заявок поки немає.</div> : <div className="divide-y divide-gray-200">{leaves.map((leave) => <div key={leave.id} className="flex flex-col gap-4 p-5 md:flex-row md:items-center md:justify-between"><div><div className="flex flex-wrap items-center gap-3"><h3 className="text-base font-semibold text-gray-900">{typeLabels[leave.type]}</h3><span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyles[leave.status]}`}>{statusLabels[leave.status]}</span></div><p className="mt-2 text-sm text-gray-600">{formatDate(leave.startDate)} — {formatDate(leave.endDate)} · {leave.daysCount} дн.</p>{leave.rejectionReason && <p className="mt-2 text-sm text-red-600">Причина: {leave.rejectionReason}</p>}</div><div className="flex flex-col items-start gap-2 md:items-end"><span className="text-xs text-gray-400">Створено {formatDate(leave.createdAt)}</span>{leave.status === 'PENDING' && <button type="button" onClick={() => void handleCancel(leave.id)} className="rounded-lg border border-red-200 px-4 py-2 text-sm font-medium text-red-600 hover:bg-red-50">Скасувати</button>}</div></div>)}</div>}
      </div>

      {isModalOpen && (
        <div className="fixed inset-0 z-40 flex items-center justify-center bg-gray-950/40 p-4">
          <div className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-2xl">
            <div className="mb-5 flex items-start justify-between gap-4"><div><h2 className="text-xl font-semibold text-gray-900">Нова заявка на відпустку</h2><p className="mt-1 text-sm text-gray-500">Заповніть тип і період відсутності.</p></div><button type="button" onClick={() => setIsModalOpen(false)} className="text-sm text-gray-500 hover:text-gray-700" aria-label="Закрити форму подання заявки">✕</button></div>
            <form className="space-y-4" onSubmit={(event) => void onSubmit(event)} noValidate>
              <div><label htmlFor="leave-type" className="mb-1 block text-sm font-medium text-gray-700">Тип</label><select id="leave-type" {...form.register('type')} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200"><option value="VACATION">Відпустка</option><option value="SICK_LEAVE">Лікарняний</option></select></div>
              <div className="grid gap-4 md:grid-cols-2"><div><label htmlFor="start-date" className="mb-1 block text-sm font-medium text-gray-700">Дата початку</label><input id="start-date" type="date" {...form.register('startDate')} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" />{form.formState.errors.startDate && <p role="alert" className="mt-1 text-sm text-red-600">{form.formState.errors.startDate.message}</p>}</div><div><label htmlFor="end-date" className="mb-1 block text-sm font-medium text-gray-700">Дата завершення</label><input id="end-date" type="date" {...form.register('endDate')} className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" />{form.formState.errors.endDate && <p role="alert" className="mt-1 text-sm text-red-600">{form.formState.errors.endDate.message}</p>}</div></div>
              <div className="rounded-xl bg-gray-50 p-4 text-sm text-gray-700"><p>Розраховано днів: <span className="font-semibold text-gray-900">{requestedDays}</span></p>{warning && <p className="mt-2 rounded-lg bg-amber-50 px-3 py-2 text-amber-700">{warning}</p>}</div>
              <div className="flex justify-end gap-3"><button type="button" onClick={() => setIsModalOpen(false)} className="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50">Скасувати</button><button type="submit" disabled={submitLeaveMutation.isPending} className="rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white hover:bg-primary-700 disabled:cursor-not-allowed disabled:bg-primary-300">{submitLeaveMutation.isPending ? 'Збереження...' : 'Подати заявку'}</button></div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
