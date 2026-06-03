import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { TextInput } from '@/shared/components/TextInput';
import { PasswordInput } from '@/shared/components/PasswordInput';
import { Button } from '@/shared/components/Button';
import { useLogin } from '@/features/auth/hooks/useLogin';
import { useLockoutCountdown, formatCountdown } from '@/features/auth/hooks/useLockoutCountdown';

const loginSchema = z.object({
  email: z
    .string()
    .min(1, 'Email is required')
    .email('Enter a valid email (e.g. user@company.com)'),
  password: z.string().min(1, 'Password is required'),
});

type LoginFormValues = z.infer<typeof loginSchema>;

interface LoginFormProps {
  onSuccess: () => void;
  onSessionExpired?: boolean;
}

export const LoginForm: React.FC<LoginFormProps> = ({ onSuccess, onSessionExpired }) => {
  const { login, isPending, loginError, clearError } = useLogin();
  const lockoutRemaining = useLockoutCountdown(
    loginError?.type === 'account_locked' ? loginError.lockedUntil : undefined
  );

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (values: LoginFormValues) => {
    clearError();
    try {
      await login(values);
      onSuccess();
    } catch {

    }
  };

  const isLocked = loginError?.type === 'account_locked' && lockoutRemaining > 0;

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      noValidate
      className="flex flex-col gap-5"
      aria-label="Login form"
    >
      {onSessionExpired && (
        <div role="status" className="rounded-lg bg-blue-50 border border-blue-200 px-4 py-3 text-sm text-blue-700">
          ℹ Your session has expired. Please sign in again.
        </div>
      )}

      {/* Auth error banner */}
      {loginError?.type === 'invalid_credentials' && (
        <div role="alert" className="rounded-lg bg-red-50 border border-red-300 px-4 py-3 text-sm text-red-700">
          ⚠ {loginError.message}
        </div>
      )}

      {/* Lockout banner */}
      {isLocked && (
        <div role="alert" className="rounded-lg bg-amber-50 border border-amber-300 px-4 py-3 text-sm text-amber-700">
          🔒 Account temporarily locked. Try again in{' '}
          <strong>{formatCountdown(lockoutRemaining)}</strong>
        </div>
      )}

      {/* Email */}
      <TextInput
        id="email"
        label="Email"
        type="email"
        autoComplete="email"
        placeholder="user@company.com"
        disabled={isPending || isLocked}
        error={errors.email?.message}
        {...register('email')}
      />

      {/* Password */}
      <PasswordInput
        id="password"
        label="Password"
        autoComplete="current-password"
        disabled={isPending || isLocked}
        error={errors.password?.message}
        {...register('password')}
      />

      <Button
        type="submit"
        isLoading={isPending}
        disabled={isLocked}
        aria-label={isLocked ? `Sign in (${formatCountdown(lockoutRemaining)} remaining)` : 'Sign in'}
      >
        {isLocked ? `🔒 Sign in (${formatCountdown(lockoutRemaining)})` : 'Sign in'}
      </Button>
    </form>
  );
};
