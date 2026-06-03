import React, { useState } from 'react';
import axios from 'axios';
import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { changePasswordApi } from '@/features/auth/api/authApi';
import { useAppSelector, useAppDispatch } from '@/shared/hooks/useAppStore';
import { setCredentials } from '@/features/auth/store/authSlice';
import type { Role } from '@/features/auth/types/auth.types';

const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Admin',
  HR_MANAGER: 'HR Manager',
  EMPLOYEE: 'Employee',
  DEPT_MANAGER: 'Department Manager',
  ACCOUNTANT: 'Accountant',
};

const passwordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Current password is required'),
    newPassword: z
      .string()
      .min(8, 'New password must be at least 8 characters')
      .regex(/[A-Z]/, 'New password must contain an uppercase letter')
      .regex(/[a-z]/, 'New password must contain a lowercase letter')
      .regex(/[0-9]/, 'New password must contain a digit'),
    confirmNewPassword: z.string().min(1, 'Please confirm the new password'),
  })
  .refine((values) => values.newPassword === values.confirmNewPassword, {
    message: 'Passwords do not match',
    path: ['confirmNewPassword'],
  });

type PasswordFormValues = z.infer<typeof passwordSchema>;

function extractErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const detail = error.response?.data as { detail?: string; errors?: string[] } | undefined;
    if (detail?.errors?.length) {
      return detail.errors.join(', ');
    }
    if (detail?.detail) {
      return detail.detail;
    }
  }
  return 'Failed to change password. Please try again.';
}

export const MyProfilePage: React.FC = () => {
  const user = useAppSelector((state) => state.auth.user);
  const token = useAppSelector((state) => state.auth.token);
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const isForced = searchParams.get('forceChange') === '1' || !!user?.mustChangePassword;
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const form = useForm<PasswordFormValues>({
    resolver: zodResolver(passwordSchema),
    defaultValues: {
      currentPassword: '',
      newPassword: '',
      confirmNewPassword: '',
    },
  });

  const changePasswordMutation = useMutation({
    mutationFn: changePasswordApi,
    onSuccess: () => {
      form.reset();
      setFeedback({ type: 'success', message: 'Password updated successfully.' });
      // Clear mustChangePassword flag in the Redux store so the banner disappears
      if (user && token) {
        dispatch(setCredentials({ user: { ...user, mustChangePassword: false }, token }));
      }
      if (isForced) {
        setTimeout(() => { navigate('/dashboard', { replace: true }); }, 1500);
      }
    },
    onError: (error: unknown) => {
      setFeedback({ type: 'error', message: extractErrorMessage(error) });
    },
  });

  if (!user) {
    return null;
  }

  const onSubmit = form.handleSubmit(async (values) => {
    setFeedback(null);
    await changePasswordMutation.mutateAsync({
      currentPassword: values.currentPassword,
      newPassword: values.newPassword,
    });
  });

  return (
    <div className="p-6 md:p-8">
      <div className="mx-auto max-w-5xl space-y-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">My Profile</h1>
          <p className="mt-1 text-sm text-gray-500">Review your account details and keep your password secure.</p>
        </div>

        {isForced && (
          <div role="alert" className="rounded-xl border border-amber-300 bg-amber-50 px-5 py-4 text-sm text-amber-800">
            <strong className="block font-semibold text-amber-900 mb-1">⚠ Password change required</strong>
            You are using a temporary password. Please change it before continuing.
          </div>
        )}

        <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_minmax(0,1.2fr)]">
          <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-primary-50 text-3xl text-primary-700">
              👤
            </div>
            <h2 className="mt-4 text-xl font-semibold text-gray-900">Account Information</h2>
            <dl className="mt-6 space-y-4 text-sm">
              <div>
                <dt className="text-gray-500">Email</dt>
                <dd className="mt-1 font-medium text-gray-900">{user.email}</dd>
              </div>
              <div>
                <dt className="text-gray-500">Role</dt>
                <dd className="mt-2 inline-flex rounded-full bg-primary-100 px-3 py-1 text-xs font-semibold text-primary-700">
                  {ROLE_LABELS[user.role]}
                </dd>
              </div>
              <div>
                <dt className="text-gray-500">Account Status</dt>
                <dd className="mt-2 flex flex-wrap gap-2">
                  <span className="inline-flex rounded-full bg-green-100 px-3 py-1 text-xs font-semibold text-green-700">
                    Active
                  </span>
                  {user.mustChangePassword && (
                    <span className="inline-flex rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-700">
                      Password change required
                    </span>
                  )}
                </dd>
              </div>
            </dl>
          </section>

          <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-xl font-semibold text-gray-900">Change Password</h2>
                <p className="mt-1 text-sm text-gray-500">
                  Use at least 8 characters with uppercase, lowercase, and a number.
                </p>
              </div>
              <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-primary-50 text-2xl text-primary-700">
                🔐
              </div>
            </div>

            {feedback && (
              <div
                role="alert"
                className={[
                  'mt-4 rounded-xl border px-4 py-3 text-sm',
                  feedback.type === 'success'
                    ? 'border-green-200 bg-green-50 text-green-700'
                    : 'border-red-200 bg-red-50 text-red-700',
                ].join(' ')}
              >
                {feedback.message}
              </div>
            )}

            <form className="mt-6 space-y-4" onSubmit={(event) => void onSubmit(event)} noValidate>
              <div>
                <label htmlFor="currentPassword" className="mb-1 block text-sm font-medium text-gray-700">
                  Current Password
                </label>
                <input
                  id="currentPassword"
                  type="password"
                  {...form.register('currentPassword')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                />
                {form.formState.errors.currentPassword && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {form.formState.errors.currentPassword.message}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="newPassword" className="mb-1 block text-sm font-medium text-gray-700">
                  New Password
                </label>
                <input
                  id="newPassword"
                  type="password"
                  {...form.register('newPassword')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                />
                {form.formState.errors.newPassword && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {form.formState.errors.newPassword.message}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="confirmNewPassword" className="mb-1 block text-sm font-medium text-gray-700">
                  Confirm New Password
                </label>
                <input
                  id="confirmNewPassword"
                  type="password"
                  {...form.register('confirmNewPassword')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                />
                {form.formState.errors.confirmNewPassword && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {form.formState.errors.confirmNewPassword.message}
                  </p>
                )}
              </div>

              <div className="pt-2">
                <button
                  type="submit"
                  disabled={changePasswordMutation.isPending}
                  className="inline-flex rounded-xl bg-primary-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-primary-700 disabled:cursor-not-allowed disabled:bg-primary-300"
                >
                  {changePasswordMutation.isPending ? 'Saving...' : 'Change Password'}
                </button>
              </div>
            </form>
          </section>
        </div>
      </div>
    </div>
  );
};
