import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useEmployee } from '../hooks/useEmployees';
import { useUpdateEmployee, useUpdateContacts, useEmployeeHistory } from '../hooks/useEmployeeProfile';
import { useDepartments } from '../hooks/useDepartments';
import { usePositions } from '../hooks/usePositions';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import { DismissModal } from '../components/DismissModal';
import { useSalary, useSetSalary } from '@/features/payroll/hooks/useSalary';
import { useEmployeeBalance } from '@/features/leave/hooks/useLeave';
import type { UpdateEmployeeRequest, UpdateContactsRequest } from '../types/employee-profile.types';
import type { SetSalaryRequest } from '@/features/payroll/types/salary.types';

const fullEditSchema = z.object({
  firstName: z.string().min(1, 'First name is required').max(100),
  lastName: z.string().min(1, 'Last name is required').max(100),
  middleName: z.string().max(100).optional(),
  dateOfBirth: z.string().min(1),
  gender: z.string().optional(),
  phone: z.string().min(1, 'Phone is required'),
  address: z.string().max(500).optional(),
  departmentId: z.string().uuid('Select a department'),
  positionId: z.string().uuid('Select a position'),
  hireDate: z.string().min(1),
  employmentType: z.enum(['FULL_TIME', 'PART_TIME']),
});

const contactsSchema = z.object({
  phone: z.string().min(1, 'Phone is required'),
  address: z.string().max(500).optional(),
});

const setSalarySchema = z.object({
  amount: z.coerce.number().positive('Amount must be greater than 0'),
  effectiveDate: z.string().optional(),
});

type FullEditValues = z.infer<typeof fullEditSchema>;
type ContactsValues = z.infer<typeof contactsSchema>;
type SetSalaryValues = z.infer<typeof setSalarySchema>;

const FIELD_LABELS: Record<string, string> = {
  departmentId: 'Department',
  positionId: 'Position',
  status: 'Status',
};

function fmt(date: string) {
  return date ? new Date(date).toLocaleDateString('en-US') : '—';
}

function extractError(err: unknown) {
  if (err && typeof err === 'object' && 'response' in err) {
    const res = (err as { response?: { data?: { detail?: unknown } } }).response;
    if (res?.data?.detail) return String(res.data.detail);
  }
  return 'An error occurred';
}

export const EmployeeProfilePage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: employee, isLoading, isError } = useEmployee(id!);
  const { data: departments } = useDepartments();
  const { data: positions } = usePositions();
  const updateEmployee = useUpdateEmployee(id!);
  const updateContacts = useUpdateContacts(id!);
  const { data: history } = useEmployeeHistory(id!);
  const { data: salaryData } = useSalary(id!);
  const setSalaryMutation = useSetSalary(id!);
  const currentYear = new Date().getFullYear();
  const { data: leaveBalance } = useEmployeeBalance(id!, currentYear, Boolean(id));

  const currentUser = useAppSelector((s) => s.auth.user);
  const role = currentUser?.role ?? '';
  const isHrOrAdmin = role === 'ADMIN' || role === 'HR_MANAGER';
  const isPayrollRole = isHrOrAdmin || role === 'ACCOUNTANT';
  const isOwnProfile = employee?.userId === currentUser?.id || false;

  const [tab, setTab] = useState<'personal' | 'work' | 'history' | 'salary'>('personal');
  const [editMode, setEditMode] = useState<'none' | 'full' | 'contacts'>('none');
  const [showDismissModal, setShowDismissModal] = useState(false);
  const [toast, setToast] = useState<{ msg: string; type: 'success' | 'error' } | null>(null);

  const showToast = (msg: string, type: 'success' | 'error') => {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 3000);
  };

  const fullForm = useForm<FullEditValues>({
    resolver: zodResolver(fullEditSchema),
    values: employee ? {
      firstName: employee.firstName,
      lastName: employee.lastName,
      middleName: employee.middleName ?? '',
      dateOfBirth: employee.dateOfBirth,
      gender: employee.gender ?? '',
      phone: employee.phone,
      address: employee.address ?? '',
      departmentId: employee.departmentId,
      positionId: employee.positionId,
      hireDate: employee.hireDate,
      employmentType: employee.employmentType,
    } : undefined,
  });

  const contactsForm = useForm<ContactsValues>({
    resolver: zodResolver(contactsSchema),
    values: employee ? { phone: employee.phone, address: employee.address ?? '' } : undefined,
  });

  const salaryForm = useForm<SetSalaryValues>({
    resolver: zodResolver(setSalarySchema),
  });

  const onFullSubmit = async (data: FullEditValues) => {
    try {
      await updateEmployee.mutateAsync(data as UpdateEmployeeRequest);
      setEditMode('none');
      showToast('Profile updated', 'success');
    } catch (err) {
      showToast(extractError(err), 'error');
    }
  };

  const onContactsSubmit = async (data: ContactsValues) => {
    try {
      await updateContacts.mutateAsync(data as UpdateContactsRequest);
      setEditMode('none');
      showToast('Contacts updated', 'success');
    } catch (err) {
      showToast(extractError(err), 'error');
    }
  };

  const onSalarySubmit = async (data: SetSalaryValues) => {
    try {
      const req: SetSalaryRequest = {
        amount: data.amount,
        effectiveDate: data.effectiveDate || undefined,
      };
      await setSalaryMutation.mutateAsync(req);
      salaryForm.reset();
      showToast('Salary updated', 'success');
    } catch (err) {
      showToast(extractError(err), 'error');
    }
  };

  if (isLoading) return (
    <div className="flex min-h-[400px] items-center justify-center" aria-busy="true">
      <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-600 border-t-transparent" />
    </div>
  );

  if (isError || !employee) return (
    <div role="alert" className="m-8 rounded-lg bg-red-50 border border-red-200 p-6 text-center text-red-700">
      Employee not found.{' '}
      <button onClick={() => navigate('/employees')} className="underline">Back to list</button>
    </div>
  );

  const visibleTabs = [
    'personal',
    'work',
    ...(isHrOrAdmin ? ['history'] : []),
    ...(isPayrollRole ? ['salary'] : []),
  ] as const;

  const tabLabels: Record<string, string> = {
    personal: 'Personal',
    work: 'Employment',
    history: 'Change History',
    salary: 'Salary',
  };

  return (
    <div className="p-6 md:p-8 max-w-4xl mx-auto">
      {toast && (
        <div role="status" aria-live="polite" className={`fixed top-4 right-4 z-50 rounded-lg px-5 py-3 text-white shadow-lg ${
          toast.type === 'success' ? 'bg-green-600' : 'bg-red-600'
        }`}>
          {toast.type === 'success' ? '✅' : '❌'} {toast.msg}
        </div>
      )}

      <button onClick={() => navigate('/employees')} className="mb-4 text-sm text-gray-500 hover:text-gray-700">
        ← Back to employees
      </button>

      <div className="flex flex-wrap items-start justify-between gap-4 mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">{employee.fullName}</h1>
          <p className="text-sm text-gray-500 mt-1">
            {employee.employeeNumber} · {employee.departmentName ?? '—'} · {employee.positionTitle ?? '—'}
          </p>
        </div>
        <div className="flex gap-2 flex-wrap">
          <span className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-medium ${
            employee.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
          }`}>
            <span className={`h-1.5 w-1.5 rounded-full ${employee.active ? 'bg-green-500' : 'bg-red-500'}`} />
            {employee.active ? 'Active' : 'Dismissed'}
          </span>
          {editMode === 'none' && isHrOrAdmin && employee.active && (
            <button onClick={() => setEditMode('full')}
              className="rounded-lg border border-primary-600 px-3 py-1.5 text-sm font-medium text-primary-600 hover:bg-primary-50 focus:outline-none focus:ring-2 focus:ring-primary-500">
              Edit
            </button>
          )}
          {editMode === 'none' && !isHrOrAdmin && isOwnProfile && employee.active && (
            <button onClick={() => setEditMode('contacts')}
              className="rounded-lg border border-primary-600 px-3 py-1.5 text-sm font-medium text-primary-600 hover:bg-primary-50 focus:outline-none focus:ring-2 focus:ring-primary-500">
              Edit Contacts
            </button>
          )}
          {editMode === 'none' && isHrOrAdmin && employee.active && (
            <button onClick={() => setShowDismissModal(true)}
              className="rounded-lg bg-red-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-red-500"
              aria-label={`Dismiss ${employee.fullName}`}>
              Dismiss
            </button>
          )}
        </div>
      </div>

      {editMode === 'none' && (
        <>
          <div className="flex gap-1 border-b mb-6" role="tablist">
            {visibleTabs.map((t) => (
              <button key={t} role="tab" aria-selected={tab === t}
                onClick={() => setTab(t as typeof tab)}
                className={`px-4 py-2 text-sm font-medium border-b-2 -mb-px transition-colors ${
                  tab === t ? 'border-primary-600 text-primary-600' : 'border-transparent text-gray-500 hover:text-gray-700'
                }`}>
                {tabLabels[t]}
              </button>
            ))}
          </div>

          {tab === 'personal' && (
            <dl className="grid grid-cols-1 sm:grid-cols-2 gap-x-8 gap-y-4">
              {[
                ['Last Name', employee.lastName],
                ['First Name', employee.firstName],
                ['Middle Name', employee.middleName],
                ['Date of Birth', fmt(employee.dateOfBirth)],
                ['Gender', employee.gender],
                ['Email', employee.email],
                ['Phone', employee.phone],
                ['Address', employee.address],
                ['Tax ID', employee.taxId ?? '—'],
                ['Passport', employee.passportNumber ?? '—'],
              ].map(([label, value]) => (
                <div key={label}>
                  <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">{label}</dt>
                  <dd className="mt-1 text-sm text-gray-900">{value ?? '—'}</dd>
                </div>
              ))}
            </dl>
          )}

          {tab === 'work' && (
            <div className="space-y-6">
              <div className="grid gap-4 sm:grid-cols-3">
                <div className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm">
                  <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">Leave Balance {currentYear}</dt>
                  <dd className="mt-2 text-2xl font-bold text-gray-900">{leaveBalance?.remainingDays ?? '—'} дн.</dd>
                  <p className="mt-1 text-sm text-gray-500">Доступно з {leaveBalance?.totalDays ?? '—'} дн.</p>
                </div>
                <div className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm">
                  <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">Used Days</dt>
                  <dd className="mt-2 text-2xl font-bold text-gray-900">{leaveBalance?.usedDays ?? '—'} дн.</dd>
                  <p className="mt-1 text-sm text-gray-500">Списання відбувається після фінального погодження.</p>
                </div>
                <div className="rounded-xl border border-gray-200 bg-white p-4 shadow-sm">
                  <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">Annual Allocation</dt>
                  <dd className="mt-2 text-2xl font-bold text-gray-900">{leaveBalance?.totalDays ?? '—'} дн.</dd>
                  <p className="mt-1 text-sm text-gray-500">Базове нарахування на рік — 24 дні.</p>
                </div>
              </div>

              <dl className="grid grid-cols-1 sm:grid-cols-2 gap-x-8 gap-y-4">
                {[
                  ['Employee #', employee.employeeNumber],
                  ['Department', employee.departmentName],
                  ['Position', employee.positionTitle],
                  ['Hire Date', fmt(employee.hireDate)],
                  ['Employment Type', employee.employmentType === 'FULL_TIME' ? 'Full Time' : 'Part Time'],
                ].map(([label, value]) => (
                  <div key={label}>
                    <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">{label}</dt>
                    <dd className="mt-1 text-sm text-gray-900">{value ?? '—'}</dd>
                  </div>
                ))}
              </dl>
            </div>
          )}

          {tab === 'history' && isHrOrAdmin && (
            <div className="overflow-hidden rounded-xl border border-gray-200">
              {!history?.length ? (
                <p className="p-6 text-sm text-gray-400 text-center">No changes recorded</p>
              ) : (
                <table className="w-full text-sm" aria-label="Change history">
                  <thead className="bg-gray-50 text-left text-xs uppercase tracking-wider text-gray-500">
                    <tr>
                      <th className="px-4 py-3">Date</th>
                      <th className="px-4 py-3">Field</th>
                      <th className="px-4 py-3">Before</th>
                      <th className="px-4 py-3">After</th>
                      <th className="px-4 py-3 hidden md:table-cell">Changed By</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {(history as import('../types/employee-profile.types').ChangeHistoryRecord[]).map((r) => (
                      <tr key={r.id} className="hover:bg-gray-50">
                        <td className="px-4 py-3 whitespace-nowrap">{new Date(r.changedAt).toLocaleString('en-US')}</td>
                        <td className="px-4 py-3">{FIELD_LABELS[r.fieldName] ?? r.fieldName}</td>
                        <td className="px-4 py-3 text-gray-500">{r.oldLabel ?? r.oldValue ?? '—'}</td>
                        <td className="px-4 py-3">{r.newLabel ?? r.newValue ?? '—'}</td>
                        <td className="px-4 py-3 text-gray-500 hidden md:table-cell">{r.changedByEmail}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}

          {tab === 'salary' && isPayrollRole && (
            <div className="space-y-6">
              <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                <h2 className="text-base font-semibold text-gray-800 mb-4">Current Salary</h2>
                {salaryData?.currentAmount != null ? (
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">Amount</dt>
                      <dd className="mt-1 text-2xl font-bold text-gray-900">
                        ${salaryData.currentAmount.toLocaleString('en-US', { minimumFractionDigits: 2 })}
                      </dd>
                    </div>
                    <div>
                      <dt className="text-xs font-semibold uppercase tracking-wide text-gray-400">Effective From</dt>
                      <dd className="mt-1 text-sm text-gray-900">{salaryData.currentEffectiveDate ? fmt(salaryData.currentEffectiveDate) : '—'}</dd>
                    </div>
                  </div>
                ) : (
                  <p className="text-sm text-gray-400">No salary set yet</p>
                )}
              </div>

              {employee.active && (
                <div className="bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
                  <h2 className="text-base font-semibold text-gray-800 mb-4">Set New Salary</h2>
                  <form onSubmit={salaryForm.handleSubmit(onSalarySubmit)} noValidate className="space-y-4 max-w-sm">
                    <div>
                      <label htmlFor="sal-amount" className="block text-sm font-medium text-gray-700 mb-1">
                        Amount ($) <span className="text-red-500">*</span>
                      </label>
                      <input id="sal-amount" type="number" step="0.01" min="0.01"
                        {...salaryForm.register('amount')}
                        className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                        aria-describedby={salaryForm.formState.errors.amount ? 'sal-amount-error' : undefined}
                      />
                      {salaryForm.formState.errors.amount && (
                        <p id="sal-amount-error" role="alert" className="mt-1 text-xs text-red-600">
                          {salaryForm.formState.errors.amount.message}
                        </p>
                      )}
                    </div>
                    <div>
                      <label htmlFor="sal-effective" className="block text-sm font-medium text-gray-700 mb-1">
                        Effective Date <span className="text-gray-400 text-xs">(defaults to 1st of next month)</span>
                      </label>
                      <input id="sal-effective" type="date"
                        {...salaryForm.register('effectiveDate')}
                        className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>
                    <button type="submit" disabled={setSalaryMutation.isPending}
                      className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50">
                      {setSalaryMutation.isPending ? 'Saving…' : 'Save Salary'}
                    </button>
                  </form>
                </div>
              )}

              {(salaryData?.history?.length ?? 0) > 0 && (
                <div className="overflow-hidden rounded-xl border border-gray-200">
                  <h2 className="text-sm font-semibold text-gray-700 px-4 py-3 border-b bg-gray-50">Salary History</h2>
                  <table className="w-full text-sm" aria-label="Salary history">
                    <thead className="bg-gray-50 text-left text-xs uppercase tracking-wider text-gray-500">
                      <tr>
                        <th className="px-4 py-3">Amount</th>
                        <th className="px-4 py-3">Effective Date</th>
                        <th className="px-4 py-3 hidden md:table-cell">Changed By</th>
                        <th className="px-4 py-3 hidden md:table-cell">Recorded At</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                      {salaryData!.history.map((r) => (
                        <tr key={r.id} className="hover:bg-gray-50">
                          <td className="px-4 py-3 font-medium">
                            ${r.amount.toLocaleString('en-US', { minimumFractionDigits: 2 })}
                          </td>
                          <td className="px-4 py-3">{fmt(r.effectiveDate)}</td>
                          <td className="px-4 py-3 text-gray-500 hidden md:table-cell">{r.changedByEmail}</td>
                          <td className="px-4 py-3 text-gray-500 hidden md:table-cell">
                            {new Date(r.createdAt).toLocaleString('en-US')}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}
        </>
      )}

      {editMode === 'full' && (
        <form onSubmit={fullForm.handleSubmit(onFullSubmit)} noValidate className="space-y-4 bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <div className="flex justify-between items-center mb-2">
            <h2 className="font-semibold text-gray-800">Edit Profile</h2>
            <button type="button" onClick={() => setEditMode('none')} className="text-sm text-gray-500 hover:text-gray-700">← Cancel</button>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {(['lastName', 'firstName'] as const).map((f) => (
              <div key={f}>
                <label htmlFor={f} className="block text-sm font-medium text-gray-700 mb-1">
                  {f === 'lastName' ? 'Last Name' : 'First Name'} *
                </label>
                <input id={f} {...fullForm.register(f)}
                  className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500" />
                {fullForm.formState.errors[f] && (
                  <span role="alert" className="text-xs text-red-600">{fullForm.formState.errors[f]?.message}</span>
                )}
              </div>
            ))}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="phone" className="block text-sm font-medium text-gray-700 mb-1">Phone *</label>
              <input id="phone" {...fullForm.register('phone')}
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500" />
              {fullForm.formState.errors.phone && (
                <span role="alert" className="text-xs text-red-600">{fullForm.formState.errors.phone.message}</span>
              )}
            </div>
            <div>
              <label htmlFor="address" className="block text-sm font-medium text-gray-700 mb-1">Address</label>
              <input id="address" {...fullForm.register('address')}
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500" />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label htmlFor="departmentId" className="block text-sm font-medium text-gray-700 mb-1">Department *</label>
              <select id="departmentId" {...fullForm.register('departmentId')}
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500">
                {departments?.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </div>
            <div>
              <label htmlFor="positionId" className="block text-sm font-medium text-gray-700 mb-1">Position *</label>
              <select id="positionId" {...fullForm.register('positionId')}
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500">
                {positions?.map((p) => <option key={p.id} value={p.id}>{p.title}</option>)}
              </select>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Employment Type *</label>
            <div className="flex gap-4">
              {[{ v: 'FULL_TIME', l: 'Full Time' }, { v: 'PART_TIME', l: 'Part Time' }].map((o) => (
                <label key={o.v} className="flex items-center gap-2 cursor-pointer">
                  <input type="radio" value={o.v} {...fullForm.register('employmentType')} className="accent-primary-600" />
                  <span className="text-sm">{o.l}</span>
                </label>
              ))}
            </div>
          </div>

          <p className="text-xs text-gray-400">⚠️ Tax ID and employee number cannot be changed</p>

          <div className="flex gap-3 pt-2">
            <button type="button" onClick={() => setEditMode('none')}
              className="flex-1 rounded-lg border border-gray-300 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50">
              Cancel
            </button>
            <button type="submit" disabled={updateEmployee.isPending}
              className="flex-1 rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 disabled:opacity-60">
              {updateEmployee.isPending ? 'Saving…' : '💾 Save Changes'}
            </button>
          </div>
        </form>
      )}

      {editMode === 'contacts' && (
        <form onSubmit={contactsForm.handleSubmit(onContactsSubmit)} noValidate className="space-y-4 bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <h2 className="font-semibold text-gray-800 mb-2">Edit Contacts</h2>

          <div>
            <label htmlFor="c-phone" className="block text-sm font-medium text-gray-700 mb-1">Phone *</label>
            <input id="c-phone" {...contactsForm.register('phone')}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500" />
            {contactsForm.formState.errors.phone && (
              <span role="alert" className="text-xs text-red-600">{contactsForm.formState.errors.phone.message}</span>
            )}
          </div>

          <div>
            <label htmlFor="c-address" className="block text-sm font-medium text-gray-700 mb-1">Address</label>
            <input id="c-address" {...contactsForm.register('address')}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500" />
          </div>

          <div className="flex gap-3 pt-2">
            <button type="button" onClick={() => setEditMode('none')}
              className="flex-1 rounded-lg border border-gray-300 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50">
              Cancel
            </button>
            <button type="submit" disabled={updateContacts.isPending}
              className="flex-1 rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 disabled:opacity-60">
              {updateContacts.isPending ? 'Saving…' : 'Save Contacts'}
            </button>
          </div>
        </form>
      )}

      {showDismissModal && (
        <DismissModal
          employee={employee}
          onClose={() => setShowDismissModal(false)}
          onSuccess={() => {
            setShowDismissModal(false);
            showToast('Employee dismissed', 'success');
          }}
        />
      )}
    </div>
  );
};
