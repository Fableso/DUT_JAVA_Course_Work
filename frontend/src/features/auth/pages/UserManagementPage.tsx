import React, { useState } from 'react';
import axios from 'axios';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useActivateUser, useCreateUser, useDeactivateUser, useUpdateUserRole, useUsers } from '@/features/auth/hooks/useUsers';
import type { Role } from '@/features/auth/types/auth.types';

const ROLE_OPTIONS = ['ADMIN', 'HR_MANAGER', 'EMPLOYEE', 'DEPT_MANAGER', 'ACCOUNTANT'] as const;

const createUserSchema = z.object({
  email: z.string().email('Enter a valid email address'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
  role: z.enum(ROLE_OPTIONS),
});

type CreateUserFormValues = z.infer<typeof createUserSchema>;

type UserFilter = Role | 'ALL';
type StatusFilter = 'active' | 'all';

const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Admin',
  HR_MANAGER: 'HR Manager',
  EMPLOYEE: 'Employee',
  DEPT_MANAGER: 'Department Manager',
  ACCOUNTANT: 'Accountant',
};

function extractErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { detail?: string; errors?: string[] } | undefined;
    if (data?.errors?.length) {
      return data.errors.join(', ');
    }
    if (data?.detail) {
      return data.detail;
    }
  }
  return 'Unable to complete the action. Please try again.';
}

function formatDateTime(value: string): string {
  return new Date(value).toLocaleString();
}

export const UserManagementPage: React.FC = () => {
  const [roleFilter, setRoleFilter] = useState<UserFilter>('ALL');
  const [statusFilter, setStatusFilter] = useState<StatusFilter>('active');
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const selectedRole = roleFilter === 'ALL' ? undefined : roleFilter;
  const selectedStatus = statusFilter === 'active' ? true : undefined;

  const { data: users, isLoading, isError } = useUsers(selectedRole, selectedStatus);
  const createUserMutation = useCreateUser();
  const updateRoleMutation = useUpdateUserRole();
  const deactivateUserMutation = useDeactivateUser();
  const activateUserMutation = useActivateUser();

  const form = useForm<CreateUserFormValues>({
    resolver: zodResolver(createUserSchema),
    defaultValues: {
      email: '',
      password: '',
      role: 'EMPLOYEE',
    },
  });

  const closeCreateModal = () => {
    setIsCreateModalOpen(false);
    form.reset({ email: '', password: '', role: 'EMPLOYEE' });
  };

  const handleCreateUser = form.handleSubmit(async (values) => {
    setFeedback(null);
    try {
      await createUserMutation.mutateAsync(values);
      setFeedback({ type: 'success', message: 'User created successfully.' });
      closeCreateModal();
    } catch (error) {
      setFeedback({ type: 'error', message: extractErrorMessage(error) });
    }
  });

  const handleRoleChange = async (id: string, role: Role) => {
    setFeedback(null);
    try {
      await updateRoleMutation.mutateAsync({ id, role });
      setFeedback({ type: 'success', message: 'User role updated successfully.' });
    } catch (error) {
      setFeedback({ type: 'error', message: extractErrorMessage(error) });
    }
  };

  const handleDeactivateUser = async (id: string, email: string) => {
    if (!window.confirm(`Deactivate ${email}?`)) {
      return;
    }

    setFeedback(null);
    try {
      await deactivateUserMutation.mutateAsync(id);
      setFeedback({ type: 'success', message: 'User deactivated successfully.' });
    } catch (error) {
      setFeedback({ type: 'error', message: extractErrorMessage(error) });
    }
  };

  const handleActivateUser = async (id: string) => {
    setFeedback(null);
    try {
      await activateUserMutation.mutateAsync(id);
      setFeedback({ type: 'success', message: 'User activated successfully.' });
    } catch (error) {
      setFeedback({ type: 'error', message: extractErrorMessage(error) });
    }
  };

  return (
    <div className="p-6 md:p-8">
      <div className="mx-auto max-w-7xl space-y-6">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">User Management</h1>
            <p className="mt-1 text-sm text-gray-500">Create users, manage roles, and control account access.</p>
          </div>
          <button
            type="button"
            onClick={() => {
              setFeedback(null);
              setIsCreateModalOpen(true);
            }}
            className="inline-flex rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-primary-700"
          >
            Create User
          </button>
        </div>

        {feedback && (
          <div
            role="alert"
            className={[
              'rounded-xl border px-4 py-3 text-sm',
              feedback.type === 'success'
                ? 'border-green-200 bg-green-50 text-green-700'
                : 'border-red-200 bg-red-50 text-red-700',
            ].join(' ')}
          >
            {feedback.message}
          </div>
        )}

        <section className="rounded-2xl border border-gray-200 bg-white p-5 shadow-sm">
          <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
            <div className="grid gap-4 md:grid-cols-2">
              <div>
                <label htmlFor="role-filter" className="mb-1 block text-sm font-medium text-gray-700">
                  Role filter
                </label>
                <select
                  id="role-filter"
                  value={roleFilter}
                  onChange={(event) => setRoleFilter(event.target.value as UserFilter)}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                >
                  <option value="ALL">All roles</option>
                  {ROLE_OPTIONS.map((role) => (
                    <option key={role} value={role}>
                      {ROLE_LABELS[role]}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="inline-flex rounded-xl border border-gray-200 bg-gray-50 p-1">
              <button
                type="button"
                onClick={() => setStatusFilter('active')}
                className={[
                  'rounded-lg px-4 py-2 text-sm font-medium transition',
                  statusFilter === 'active'
                    ? 'bg-white text-primary-700 shadow-sm'
                    : 'text-gray-600 hover:text-gray-900',
                ].join(' ')}
              >
                Active
              </button>
              <button
                type="button"
                onClick={() => setStatusFilter('all')}
                className={[
                  'rounded-lg px-4 py-2 text-sm font-medium transition',
                  statusFilter === 'all'
                    ? 'bg-white text-primary-700 shadow-sm'
                    : 'text-gray-600 hover:text-gray-900',
                ].join(' ')}
              >
                All
              </button>
            </div>
          </div>

          <div className="mt-5 overflow-hidden rounded-2xl border border-gray-200">
            {isLoading ? (
              <div className="flex min-h-[260px] items-center justify-center bg-white">
                <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-600 border-t-transparent" />
              </div>
            ) : isError ? (
              <div className="bg-white p-6 text-sm text-red-600">Failed to load users. Please refresh the page.</div>
            ) : !users?.length ? (
              <div className="bg-white p-8 text-center text-sm text-gray-500">No users match the selected filters.</div>
            ) : (
              <div className="overflow-x-auto bg-white">
                <table className="min-w-full text-sm" aria-label="System users table">
                  <thead className="bg-gray-50 text-left text-xs font-semibold uppercase tracking-wider text-gray-500">
                    <tr>
                      <th className="px-6 py-3">Email</th>
                      <th className="px-6 py-3">Role</th>
                      <th className="px-6 py-3">Status</th>
                      <th className="px-6 py-3">Created At</th>
                      <th className="px-6 py-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-100">
                    {users.map((user) => (
                      <tr key={user.id} className="align-top">
                        <td className="px-6 py-4 font-medium text-gray-900">{user.email}</td>
                        <td className="px-6 py-4">
                          <select
                            value={user.role}
                            onChange={(event) => void handleRoleChange(user.id, event.target.value as Role)}
                            disabled={updateRoleMutation.isPending}
                            className="rounded-lg border border-gray-300 px-3 py-2 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200 disabled:bg-gray-100"
                            aria-label={`Change role for ${user.email}`}
                          >
                            {ROLE_OPTIONS.map((role) => (
                              <option key={role} value={role}>
                                {ROLE_LABELS[role]}
                              </option>
                            ))}
                          </select>
                        </td>
                        <td className="px-6 py-4">
                          <div className="flex flex-col gap-2">
                            <span
                              className={[
                                'inline-flex w-fit rounded-full px-3 py-1 text-xs font-semibold',
                                user.active
                                  ? 'bg-green-100 text-green-700'
                                  : 'bg-gray-100 text-gray-700',
                              ].join(' ')}
                            >
                              {user.active ? 'Active' : 'Inactive'}
                            </span>
                            {user.mustChangePassword && (
                              <span className="inline-flex w-fit rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-700">
                                Must change password
                              </span>
                            )}
                          </div>
                        </td>
                        <td className="px-6 py-4 text-gray-600">{formatDateTime(user.createdAt)}</td>
                        <td className="px-6 py-4 text-right">
                          {user.active ? (
                            <button
                              type="button"
                              onClick={() => void handleDeactivateUser(user.id, user.email)}
                              disabled={deactivateUserMutation.isPending}
                              className="rounded-lg border border-red-200 px-3 py-2 text-sm font-medium text-red-600 transition hover:bg-red-50 disabled:cursor-not-allowed disabled:opacity-60"
                            >
                              Deactivate
                            </button>
                          ) : (
                            <button
                              type="button"
                              onClick={() => void handleActivateUser(user.id)}
                              disabled={activateUserMutation.isPending}
                              className="rounded-lg border border-green-200 px-3 py-2 text-sm font-medium text-green-700 transition hover:bg-green-50 disabled:cursor-not-allowed disabled:opacity-60"
                            >
                              Activate
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </section>
      </div>

      {isCreateModalOpen && (
        <div className="fixed inset-0 z-40 flex items-center justify-center bg-gray-950/40 p-4">
          <div className="w-full max-w-lg rounded-3xl bg-white p-6 shadow-2xl">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-xl font-semibold text-gray-900">Create User</h2>
                <p className="mt-1 text-sm text-gray-500">Add a new system user and assign an initial role.</p>
              </div>
              <button
                type="button"
                onClick={closeCreateModal}
                className="rounded-lg p-2 text-gray-400 transition hover:bg-gray-100 hover:text-gray-600"
                aria-label="Close create user dialog"
              >
                ✕
              </button>
            </div>

            <form className="mt-6 space-y-4" onSubmit={(event) => void handleCreateUser(event)} noValidate>
              <div>
                <label htmlFor="email" className="mb-1 block text-sm font-medium text-gray-700">
                  Email
                </label>
                <input
                  id="email"
                  type="email"
                  {...form.register('email')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                />
                {form.formState.errors.email && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {form.formState.errors.email.message}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="password" className="mb-1 block text-sm font-medium text-gray-700">
                  Password
                </label>
                <input
                  id="password"
                  type="password"
                  {...form.register('password')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                />
                {form.formState.errors.password && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {form.formState.errors.password.message}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="role" className="mb-1 block text-sm font-medium text-gray-700">
                  Role
                </label>
                <select
                  id="role"
                  {...form.register('role')}
                  className="w-full rounded-xl border border-gray-300 px-3 py-2.5 text-sm outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-200"
                >
                  {ROLE_OPTIONS.map((role) => (
                    <option key={role} value={role}>
                      {ROLE_LABELS[role]}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={closeCreateModal}
                  className="rounded-xl border border-gray-300 px-4 py-2.5 text-sm font-medium text-gray-700 transition hover:bg-gray-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createUserMutation.isPending}
                  className="rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-primary-700 disabled:cursor-not-allowed disabled:bg-primary-300"
                >
                  {createUserMutation.isPending ? 'Creating...' : 'Create User'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
