
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useDepartments } from '../hooks/useDepartments';
import { usePositions } from '../hooks/usePositions';
import { useCreateEmployee } from '../hooks/useEmployees';
import type { CreateEmployeeRequest } from '../types/employee.types';

const step1Schema = z.object({
  firstName: z.string().min(1, 'First name is required').max(100),
  lastName: z.string().min(1, 'Last name is required').max(100),
  middleName: z.string().max(100).optional(),
  dateOfBirth: z.string().min(1, 'Date of birth is required'),
  gender: z.enum(['MALE', 'FEMALE', 'OTHER']).optional(),
  email: z.string().min(1, 'Email is required').email('Enter a valid email'),
  phone: z.string().regex(/^\+380\d{9}$/, 'Format: +380XXXXXXXXX'),
  address: z.string().max(500).optional(),
  taxId: z.string().regex(/^\d{10}$/, 'Tax ID must be exactly 10 digits'),
  passportNumber: z.string().min(1, 'Passport number is required').max(20),
});

const step2Schema = z.object({
  departmentId: z.string().uuid('Select a department'),
  positionId: z.string().uuid('Select a position'),
  hireDate: z.string().min(1, 'Hire date is required'),
  employmentType: z.enum(['FULL_TIME', 'PART_TIME']),
  salary: z.coerce.number().positive('Salary must be greater than 0').optional().or(z.literal(undefined)),
});

type Step1Values = z.infer<typeof step1Schema>;
type Step2Values = z.infer<typeof step2Schema>;

const StepIndicator: React.FC<{ step: 1 | 2 }> = ({ step }) => (
  <div className="flex items-center gap-2 text-sm" aria-label={`Step ${step} of 2`}>
    {[1, 2].map((s) => (
      <React.Fragment key={s}>
        <span className={`flex h-7 w-7 items-center justify-center rounded-full text-xs font-bold ${
          s <= step ? 'bg-primary-600 text-white' : 'border-2 border-gray-300 text-gray-400'
        }`}>
          {s}
        </span>
        {s === 1 && <div className={`h-0.5 w-8 ${step === 2 ? 'bg-primary-600' : 'bg-gray-200'}`} />}
      </React.Fragment>
    ))}
  </div>
);

// ── Field wrapper ─────────────────────────────────────────────────────────────

const Field: React.FC<{ label: string; id: string; required?: boolean; error?: string; children: React.ReactNode }> = ({
  label, id, required, error, children,
}) => (
  <div>
    <label htmlFor={id} className="block text-sm font-medium text-gray-700 mb-1">
      {label} {required && <span aria-hidden="true" className="text-red-500">*</span>}
    </label>
    {children}
    {error && <span id={`${id}-error`} role="alert" className="mt-1 text-xs text-red-600">{error}</span>}
  </div>
);

const inputCls = (hasError: boolean) =>
  `w-full rounded-lg border px-3 py-2 text-sm focus:outline-none focus:ring-1 ${
    hasError ? 'border-red-400 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary-500 focus:ring-primary-500'
  }`;

// ── Main page ─────────────────────────────────────────────────────────────────

export const NewEmployeePage: React.FC = () => {
  const navigate = useNavigate();
  const [step, setStep] = useState<1 | 2>(1);
  const [step1Data, setStep1Data] = useState<Step1Values | null>(null);
  const [serverError, setServerError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);

  const { data: departments } = useDepartments();
  const { data: positions } = usePositions();
  const createEmployee = useCreateEmployee();

  // ── Step 1 form ────────────────────────────────────────────────────────────
  const form1 = useForm<Step1Values>({ resolver: zodResolver(step1Schema) });

  const onStep1Submit = (data: Step1Values) => {
    setStep1Data(data);
    setStep(2);
  };

  // ── Step 2 form ────────────────────────────────────────────────────────────
  const form2 = useForm<Step2Values>({
    resolver: zodResolver(step2Schema),
    defaultValues: { employmentType: 'FULL_TIME' },
  });

  const onStep2Submit = async (data: Step2Values) => {
    if (!step1Data) return;
    setServerError(null);

    const payload: CreateEmployeeRequest = {
      ...step1Data,
      departmentId: data.departmentId,
      positionId: data.positionId,
      hireDate: data.hireDate,
      employmentType: data.employmentType,
      salary: data.salary,
    };

    try {
      const employee = await createEmployee.mutateAsync(payload);
      setSuccessMsg(`Employee added. Employee # ${employee.employeeNumber}`);
      setTimeout(() => navigate(`/employees/${employee.id}`), 1800);
    } catch (err: unknown) {
      setServerError(extractErrorMessage(err));
    }
  };

  // ── Render ─────────────────────────────────────────────────────────────────
  return (
    <div className="p-6 md:p-8 max-w-2xl mx-auto">
      {/* Success toast */}
      {successMsg && (
        <div role="status" aria-live="polite" className="fixed top-4 right-4 z-50 flex items-center gap-2 rounded-lg bg-green-600 px-5 py-3 text-white shadow-lg">
          <span>✅</span> {successMsg}
        </div>
      )}

      {/* Header */}
      <div className="mb-6 flex items-center justify-between">
        <button onClick={() => step === 1 ? navigate('/employees') : setStep(1)}
          className="text-sm text-gray-500 hover:text-gray-700 focus:outline-none"
          aria-label="Back">
          ← Back
        </button>
        <h1 className="text-xl font-bold text-gray-900">New Employee</h1>
        <StepIndicator step={step} />
      </div>

      {/* ── STEP 1 ── */}
      {step === 1 && (
        <form onSubmit={form1.handleSubmit(onStep1Submit)} noValidate className="space-y-4 bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <h2 className="font-semibold text-gray-800 mb-4">Step 1 — Personal Information</h2>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Last name" id="lastName" required error={form1.formState.errors.lastName?.message}>
              <input id="lastName" {...form1.register('lastName')} aria-describedby="lastName-error"
                className={inputCls(!!form1.formState.errors.lastName)} placeholder="Smith" />
            </Field>
            <Field label="First name" id="firstName" required error={form1.formState.errors.firstName?.message}>
              <input id="firstName" {...form1.register('firstName')} aria-describedby="firstName-error"
                className={inputCls(!!form1.formState.errors.firstName)} placeholder="John" />
            </Field>
          </div>

          <Field label="Middle name" id="middleName" error={form1.formState.errors.middleName?.message}>
            <input id="middleName" {...form1.register('middleName')}
              className={inputCls(false)} placeholder="(optional)" />
          </Field>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Date of birth" id="dateOfBirth" required error={form1.formState.errors.dateOfBirth?.message}>
              <input id="dateOfBirth" type="date" {...form1.register('dateOfBirth')} aria-describedby="dateOfBirth-error"
                className={inputCls(!!form1.formState.errors.dateOfBirth)} />
            </Field>
            <Field label="Gender" id="gender" error={form1.formState.errors.gender?.message}>
              <select id="gender" {...form1.register('gender')} className={inputCls(false)}>
                <option value="">— Not specified</option>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </Field>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Email" id="email" required error={form1.formState.errors.email?.message}>
              <input id="email" type="email" {...form1.register('email')} aria-describedby="email-error"
                className={inputCls(!!form1.formState.errors.email)} placeholder="ivan@company.com" />
            </Field>
            <Field label="Phone" id="phone" required error={form1.formState.errors.phone?.message}>
              <input id="phone" type="tel" {...form1.register('phone')} aria-describedby="phone-error"
                className={inputCls(!!form1.formState.errors.phone)} placeholder="+380671234567" />
            </Field>
          </div>

          <Field label="Address" id="address">
            <input id="address" {...form1.register('address')}
              className={inputCls(false)} placeholder="123 Main St, City" />
          </Field>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Tax ID" id="taxId" required error={form1.formState.errors.taxId?.message}>
              <input id="taxId" {...form1.register('taxId')} aria-describedby="taxId-error"
                className={inputCls(!!form1.formState.errors.taxId)} placeholder="1234567890" maxLength={10} />
            </Field>
            <Field label="Passport number" id="passportNumber" required error={form1.formState.errors.passportNumber?.message}>
              <input id="passportNumber" {...form1.register('passportNumber')} aria-describedby="passportNumber-error"
                className={inputCls(!!form1.formState.errors.passportNumber)} placeholder="АА123456" />
            </Field>
          </div>

          <div className="flex justify-end pt-2">
            <button type="submit"
              className="rounded-lg bg-primary-600 px-6 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500">
              Next →
            </button>
          </div>
        </form>
      )}

      {/* ── STEP 2 ── */}
      {step === 2 && (
        <form onSubmit={form2.handleSubmit(onStep2Submit)} noValidate className="space-y-4 bg-white rounded-xl border border-gray-200 p-6 shadow-sm">
          <h2 className="font-semibold text-gray-800 mb-4">Step 2 — Work Information</h2>

          {serverError && (
            <div role="alert" className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700">
              {serverError}
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Department" id="departmentId" required error={form2.formState.errors.departmentId?.message}>
              <select id="departmentId" {...form2.register('departmentId')} aria-describedby="departmentId-error"
                className={inputCls(!!form2.formState.errors.departmentId)}>
                <option value="">Select department</option>
                {departments?.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
            </Field>
            <Field label="Position" id="positionId" required error={form2.formState.errors.positionId?.message}>
              <select id="positionId" {...form2.register('positionId')} aria-describedby="positionId-error"
                className={inputCls(!!form2.formState.errors.positionId)}>
                <option value="">Select position</option>
                {positions?.map((p) => <option key={p.id} value={p.id}>{p.title}</option>)}
              </select>
            </Field>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Field label="Hire date" id="hireDate" required error={form2.formState.errors.hireDate?.message}>
              <input id="hireDate" type="date" {...form2.register('hireDate')} aria-describedby="hireDate-error"
                className={inputCls(!!form2.formState.errors.hireDate)} />
            </Field>
            <Field label="Salary (gross)" id="salary" error={form2.formState.errors.salary?.message}>
              <input id="salary" type="number" step="0.01" {...form2.register('salary')}
                className={inputCls(!!form2.formState.errors.salary)} placeholder="50000" />
            </Field>
          </div>

          <fieldset>
            <legend className="block text-sm font-medium text-gray-700 mb-2">
              Employment type <span aria-hidden="true" className="text-red-500">*</span>
            </legend>
            <div className="flex gap-6">
              {[{ value: 'FULL_TIME', label: 'Full-time' }, { value: 'PART_TIME', label: 'Part-time' }].map((opt) => (
                <label key={opt.value} className="flex items-center gap-2 cursor-pointer">
                  <input type="radio" value={opt.value} {...form2.register('employmentType')}
                    className="accent-primary-600" />
                  <span className="text-sm text-gray-700">{opt.label}</span>
                </label>
              ))}
            </div>
          </fieldset>

          {/* Info box */}
          <div className="rounded-lg bg-blue-50 border border-blue-200 px-4 py-3 text-sm text-blue-700">
            <strong>ℹ️ Will be done automatically:</strong>
            <ul className="mt-1 ml-4 list-disc space-y-0.5">
              <li>A unique employee number will be assigned</li>
              <li>A user account with the 'Employee' role will be created</li>
              <li>An invitation will be sent to the email address</li>
            </ul>
          </div>

          <div className="flex gap-3 pt-2">
            <button type="button" onClick={() => setStep(1)}
              className="flex-1 rounded-lg border border-gray-300 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-gray-400">
              ← Back
            </button>
            <button type="submit" disabled={createEmployee.isPending}
              aria-disabled={createEmployee.isPending}
              className="flex-1 rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 disabled:opacity-60 focus:outline-none focus:ring-2 focus:ring-primary-500">
              {createEmployee.isPending ? 'Saving...' : '💾 Save'}
            </button>
          </div>
        </form>
      )}
    </div>
  );
};

function extractErrorMessage(err: unknown): string {
  if (err && typeof err === 'object' && 'response' in err) {
    const res = (err as { response?: { data?: { detail?: unknown } } }).response;
    if (res?.data?.detail) return String(res.data.detail);
  }
  return 'An error occurred. Please try again.';
}
