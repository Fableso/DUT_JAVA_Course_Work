import React from 'react';
import { useSearchParams } from 'react-router-dom';
import { LoginForm } from '@/features/auth/components/LoginForm';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import { useNavigate } from 'react-router-dom';
import { useEffect } from 'react';
import type { Role } from '@/features/auth/types/auth.types';

const ROLE_REDIRECT: Record<Role, string> = {
  ADMIN: '/dashboard',
  HR_MANAGER: '/dashboard',
  ACCOUNTANT: '/dashboard',
  DEPT_MANAGER: '/dashboard',
  EMPLOYEE: '/dashboard',
};

export const LoginPage: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const sessionExpired = searchParams.get('reason') === 'session_expired';
  const { isAuthenticated, user } = useAppSelector((s) => s.auth);

  useEffect(() => {
    if (isAuthenticated && user) {
      if (user.mustChangePassword) {
        navigate('/my-profile?forceChange=1', { replace: true });
      } else {
        navigate(ROLE_REDIRECT[user.role] ?? '/dashboard', { replace: true });
      }
    }
  }, [isAuthenticated, user, navigate]);

  const handleSuccess = () => {

  };

  return (
    <main
      className="flex min-h-screen flex-col items-center justify-center bg-gray-50 px-4"
      aria-label="Login page"
    >
      <div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-lg">
        <div className="mb-8 text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-primary-600 text-white text-2xl font-bold select-none">
            HR
          </div>
          <h1 className="text-2xl font-bold text-gray-900">Sign in</h1>
          <p className="mt-1 text-sm text-gray-500">HR Management System</p>
        </div>
        <LoginForm onSuccess={handleSuccess} onSessionExpired={sessionExpired} />
      </div>
      <p className="mt-6 text-xs text-gray-400">© 2026 HRMS. All rights reserved.</p>
    </main>
  );
};
