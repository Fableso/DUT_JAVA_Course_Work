import React, { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import type { Position, PositionRequest } from '../types/position.types';

const schema = z.object({
  title: z.string().min(1, 'Position title is required').max(100, 'Maximum 100 characters'),
  description: z.string().max(500, 'Maximum 500 characters').optional(),
});

type FormValues = z.infer<typeof schema>;

interface PositionModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSubmit: (data: PositionRequest) => void;
  isSubmitting: boolean;
  position?: Position | null;
  error?: string | null;
}

export const PositionModal: React.FC<PositionModalProps> = ({
  isOpen,
  onClose,
  onSubmit,
  isSubmitting,
  position,
  error,
}) => {
  const isEdit = Boolean(position);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { title: '', description: '' },
  });

  useEffect(() => {
    if (position) {
      reset({ title: position.title, description: position.description ?? '' });
    } else {
      reset({ title: '', description: '' });
    }
  }, [position, reset]);

  if (!isOpen) return null;

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="pos-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 px-4"
    >
      <div className="w-full max-w-md rounded-xl bg-white shadow-xl">
        {/* Header */}
        <div className="flex items-center justify-between border-b px-6 py-4">
          <h2 id="pos-modal-title" className="text-lg font-semibold text-gray-900">
            {isEdit ? 'Edit Position' : 'New Position'}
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

          {/* Title */}
          <div>
            <label htmlFor="pos-title" className="block text-sm font-medium text-gray-700 mb-1">
              Position title <span aria-hidden="true" className="text-red-500">*</span>
            </label>
            <input
              id="pos-title"
              type="text"
              {...register('title')}
              aria-describedby={errors.title ? 'pos-title-error' : undefined}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
              placeholder="Наприклад: Senior Developer"
            />
            {errors.title && (
              <span id="pos-title-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.title.message}
              </span>
            )}
          </div>

          {/* Description */}
          <div>
            <label htmlFor="pos-desc" className="block text-sm font-medium text-gray-700 mb-1">
              Description
            </label>
            <textarea
              id="pos-desc"
              rows={3}
              {...register('description')}
              aria-describedby={errors.description ? 'pos-desc-error' : undefined}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500 resize-none"
              placeholder="Brief description of the position"
            />
            {errors.description && (
              <span id="pos-desc-error" role="alert" className="mt-1 text-xs text-red-600">
                {errors.description.message}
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
