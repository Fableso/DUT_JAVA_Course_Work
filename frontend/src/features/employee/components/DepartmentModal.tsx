import React, { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import type { Department, DepartmentRequest } from '../types/department.types';

const schema = z.object({
  name: z.string().min(1, 'Department name is required').max(100, 'Maximum 100 characters'),
  description: z.string().max(500, 'Maximum 500 characters').optional(),
  managerId: z.string().uuid('Invalid UUID').optional().or(z.literal('')).transform(v => v || null),
});

type FormValues = z.infer<typeof schema>;

interface DepartmentModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: DepartmentRequest) => void;
  isSubmitting: boolean;
  department?: Department | null;
  error?: string | null;
}

export const DepartmentModal: React.FC<DepartmentModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isSubmitting,
  department,
  error,
}) => {
  const isEdit = Boolean(department);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { name: '', description: '', managerId: '' },
  });

  useEffect(() => {
    if (department) {
      reset({
        name: department.name,
        description: department.description ?? '',
        managerId: department.managerId ?? '',
      });
    } else {
      reset({ name: '', description: '', managerId: '' });
    }
  }, [department, reset]);

  if (!isOpen) return null;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="dept-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4"
    >
      <div className="w-full max-w-md rounded-xl bg-white shadow-xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b px-6 py-4">
          <h2 id="dept-modal-title" className="text-lg font-semibold text-gray-900">
            {isEdit ? 'Edit Department' : 'New Department'}
          </h2>
          <button
            onClick={onClose}
            aria-label="Close dialog"
            className="text-gray-400 hover:text-gray-600 focus:outline-none focus:ring-2 focus:ring-primary-500 rounded"
          >
            ✕
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit(onSubmit)} noValidate className="px-6 py-5 space-y-4">
          {/* Server error */}
          {error && (
            <div role="alert" className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-sm text-red-700">
              {error}
            </div>
          )}

          {/* Name */}
          <div>
            <label htmlFor="dept-name" className="block text-sm font-medium text-gray-700 mb-1">
              Department name <span aria-hidden="true" className="text-red-500">*</span>
            </label>
            <input
              id="dept-name"
              type="text"
              {...register('name')}
              aria-describedby={errors.name ? 'dept-name-error' : undefined}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
              placeholder="e.g. Engineering"
            />
            {errors.name && (
              <span id="dept-name-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.name.message}
              </span>
            )}
          </div>

          {/* Description */}
          <div>
            <label htmlFor="dept-desc" className="block text-sm font-medium text-gray-700 mb-1">
              Description
            </label>
            <textarea
              id="dept-desc"
              rows={3}
              {...register('description')}
              aria-describedby={errors.description ? 'dept-desc-error' : undefined}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500 resize-none"
              placeholder="Brief description of the department"
            />
            {errors.description && (
              <span id="dept-desc-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.description.message}
              </span>
            )}
          </div>

          {/* Manager ID */}
          <div>
            <label htmlFor="dept-manager" className="block text-sm font-medium text-gray-700 mb-1">
              Manager ID <span className="text-xs text-gray-400">(UUID, optional)</span>
            </label>
            <input
              id="dept-manager"
              type="text"
              {...register('managerId')}
              aria-describedby={errors.managerId ? 'dept-manager-error' : undefined}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
              placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
            />
            {errors.managerId && (
              <span id="dept-manager-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.managerId.message}
              </span>
            )}
          </div>

          {/* Actions */}
          <div className="flex gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 rounded-lg border border-gray-300 px-4 py-2.5 text-sm font-semibold text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-gray-400"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              aria-disabled={isSubmitting}
              className="flex-1 rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 disabled:opacity-60 focus:outline-none focus:ring-2 focus:ring-primary-500"
            >
              {isSubmitting ? 'Saving...' : isEdit ? 'Save' : 'Create'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
