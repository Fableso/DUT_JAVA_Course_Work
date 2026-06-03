
import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useDismissEmployee } from '../hooks/useDismiss';
import type { Employee } from '../types/employee.types';

const schema = z.object({
  dismissalDate: z
    .string()
    .min(1, 'Dismissal date is required'),
  reason: z
    .string()
    .min(5, 'Reason must be at least 5 characters')
    .max(1000, 'Reason is too long'),
});

type FormValues = z.infer<typeof schema>;

interface Props {
  employee: Employee;
  onClose: () => void;
  onSuccess: () => void;
}

export const DismissModal: React.FC<Props> = ({ employee, onClose, onSuccess }) => {
  const dismiss = useDismissEmployee(employee.id);
  const today = new Date().toISOString().split('T')[0];
  const maxDate = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { dismissalDate: today, reason: '' },
  });

  const onSubmit = async (values: FormValues) => {
    await dismiss.mutateAsync(values);
    onSuccess();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl">
        {/* Header */}
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-semibold text-gray-900">⚠️ Dismiss Employee</h2>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600 text-xl leading-none">×</button>
        </div>

        <p className="text-sm text-gray-600 mb-4">
          <span className="font-medium">{employee.fullName}</span> ({employee.employeeNumber})
        </p>

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
          {/* Dismissal date */}
          <div>
            <label htmlFor="dismissalDate" className="block text-sm font-medium text-gray-700 mb-1">
              Dismissal date <span className="text-red-500">*</span>
            </label>
            <input
              id="dismissalDate"
              type="date"
              min={employee.hireDate}
              max={maxDate}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-red-500"
              {...register('dismissalDate')}
              aria-describedby="dismissalDate-error"
            />
            {errors.dismissalDate && (
              <p id="dismissalDate-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.dismissalDate.message}
              </p>
            )}
          </div>

          {/* Reason */}
          <div>
            <label htmlFor="reason" className="block text-sm font-medium text-gray-700 mb-1">
              Reason for dismissal <span className="text-red-500">*</span>
            </label>
            <textarea
              id="reason"
              rows={3}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-red-500"
              placeholder="Min. 5 characters"
              {...register('reason')}
              aria-describedby="reason-error"
            />
            {errors.reason && (
              <p id="reason-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.reason.message}
              </p>
            )}
          </div>

          {/* Warning */}
          <p className="rounded-lg bg-red-50 border border-red-200 px-3 py-2 text-xs text-red-700">
            ⚠️ After confirmation, system access will be revoked.
          </p>

          {/* Server error */}
          {dismiss.isError && (
            <p role="alert" className="text-xs text-red-600">
              {(dismiss.error as { response?: { data?: { detail?: string } } })?.response?.data?.detail ??
                'An error occurred. The employee may already be dismissed.'}
            </p>
          )}

          {/* Actions */}
          <div className="flex justify-end gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-gray-300 px-4 py-2 text-sm text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="rounded-lg bg-red-600 px-4 py-2 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-60"
              aria-label={`Confirm dismissal of ${employee.fullName}`}
            >
              {isSubmitting ? 'Saving...' : '🗑 Dismiss'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
