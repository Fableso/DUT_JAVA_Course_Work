
import React, { useEffect, useMemo, useState } from 'react';
import { useDepartments } from '@/features/employee/hooks/useDepartments';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import { useLeaveCalendar } from '../hooks/useLeave';
import type { CalendarEvent } from '../types/leave.types';

const formatDate = (value: Date) => value.toLocaleDateString('uk-UA', { day: '2-digit', month: '2-digit' });
const sameDay = (left: Date, right: Date) => left.getFullYear() === right.getFullYear() && left.getMonth() === right.getMonth() && left.getDate() === right.getDate();
const isWithin = (date: Date, startDate: string, endDate: string) => {
  const current = new Date(`${date.toISOString().slice(0, 10)}T00:00:00`);
  const start = new Date(`${startDate}T00:00:00`);
  const end = new Date(`${endDate}T00:00:00`);
  return current >= start && current <= end;
};
const buildCalendarDays = (year: number, month: number) => {
  const first = new Date(year, month - 1, 1);
  const start = new Date(first);
  const weekday = (first.getDay() + 6) % 7;
  start.setDate(first.getDate() - weekday);
  return Array.from({ length: 42 }, (_, index) => { const day = new Date(start); day.setDate(start.getDate() + index); return day; });
};
const buildTooltip = (event: CalendarEvent) => `${event.fullName} • ${event.type === 'VACATION' ? 'Відпустка' : 'Лікарняний'} • ${new Date(event.startDate).toLocaleDateString('uk-UA')} - ${new Date(event.endDate).toLocaleDateString('uk-UA')}`;

export const LeaveCalendarPage: React.FC = () => {
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [selectedDepartmentId, setSelectedDepartmentId] = useState<string | undefined>(undefined);
  const user = useAppSelector((state) => state.auth.user);
  const isHr = user?.role === 'HR_MANAGER' || user?.role === 'ADMIN';
  const { data: departments } = useDepartments();
  useEffect(() => { if (isHr && !selectedDepartmentId && departments?.length) setSelectedDepartmentId(departments[0].id); }, [departments, isHr, selectedDepartmentId]);
  const { data: events, isLoading, isError } = useLeaveCalendar(isHr ? selectedDepartmentId : undefined, year, month);
  const days = useMemo(() => buildCalendarDays(year, month), [year, month]);
  const monthLabel = useMemo(() => new Date(year, month - 1, 1).toLocaleDateString('uk-UA', { month: 'long', year: 'numeric' }), [year, month]);
  const navigateMonth = (delta: number) => { const date = new Date(year, month - 1 + delta, 1); setYear(date.getFullYear()); setMonth(date.getMonth() + 1); };

  return (
    <div className="mx-auto max-w-7xl p-6 md:p-8">
      <div className="mb-6 flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between"><div><h1 className="text-2xl font-bold text-gray-900">Календар відсутностей</h1><p className="mt-1 text-sm text-gray-500">Показуються лише погоджені відсутності. Відпустка — зелений, лікарняний — жовтий.</p></div><div className="flex flex-col gap-3 sm:flex-row sm:items-center">{isHr && <select value={selectedDepartmentId ?? ''} onChange={(event) => setSelectedDepartmentId(event.target.value || undefined)} className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-2 focus:ring-primary-200" aria-label="Вибір підрозділу для календаря відсутностей"><option value="">Усі підрозділи</option>{departments?.map((department) => <option key={department.id} value={department.id}>{department.name}</option>)}</select>}<div className="flex items-center gap-2"><button type="button" onClick={() => navigateMonth(-1)} className="rounded-lg border border-gray-300 px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50">← Попередній</button><span className="min-w-48 text-center text-sm font-semibold capitalize text-gray-900">{monthLabel}</span><button type="button" onClick={() => navigateMonth(1)} className="rounded-lg border border-gray-300 px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50">Наступний →</button></div></div></div>
      <div className="mb-4 flex flex-wrap gap-3 text-sm"><span className="inline-flex items-center gap-2 rounded-full bg-green-50 px-3 py-1 text-green-700"><span className="h-3 w-3 rounded-full bg-green-500" /> Відпустка</span><span className="inline-flex items-center gap-2 rounded-full bg-yellow-50 px-3 py-1 text-yellow-700"><span className="h-3 w-3 rounded-full bg-yellow-400" /> Лікарняний</span></div>
      {isLoading ? <div className="rounded-2xl border border-gray-200 bg-white p-6 text-sm text-gray-500 shadow-sm">Завантаження...</div> : isError ? <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-sm text-red-700 shadow-sm">Не вдалося завантажити календар відсутностей.</div> : <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm"><div className="grid grid-cols-7 border-b border-gray-200 bg-gray-50 text-center text-xs font-semibold uppercase tracking-wide text-gray-500">{['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Нд'].map((label) => <div key={label} className="px-2 py-3">{label}</div>)}</div><div className="grid grid-cols-7">{days.map((day) => { const eventsForDay = (events ?? []).filter((event) => isWithin(day, event.startDate, event.endDate)); const isCurrentMonth = day.getMonth() + 1 === month; const isToday = sameDay(day, new Date()); return <div key={day.toISOString()} className={`min-h-32 border border-gray-100 p-2 ${isCurrentMonth ? 'bg-white' : 'bg-gray-50'} ${isToday ? 'ring-2 ring-primary-200' : ''}`}><div className="mb-2 flex items-center justify-between"><span className={`text-sm font-semibold ${isCurrentMonth ? 'text-gray-900' : 'text-gray-400'}`}>{day.getDate()}</span><span className="text-[10px] text-gray-400">{formatDate(day)}</span></div><div className="space-y-1">{eventsForDay.map((event) => <div key={`${event.employeeId}-${event.startDate}-${event.type}`} title={buildTooltip(event)} className={`truncate rounded-md px-2 py-1 text-xs font-medium ${event.type === 'VACATION' ? 'bg-green-100 text-green-700' : 'bg-yellow-100 text-yellow-800'}`}>{event.fullName}</div>)}</div></div>; })}</div></div>}
    </div>
  );
};
