

import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { useAppDispatch } from '@/shared/hooks/useAppStore';
import { setCredentials } from '@/features/auth/store/authSlice';
import { loginApi } from '@/features/auth/api/authApi';
import type { LoginRequest } from '@/features/auth/types/auth.types';
import axios from 'axios';

export interface LoginError {
  type: 'invalid_credentials' | 'account_locked' | 'unknown';
  message: string;
  lockedUntil?: string;
}

export function useLogin() {
  const dispatch = useAppDispatch();
  const [loginError, setLoginError] = useState<LoginError | null>(null);

  const mutation = useMutation({
    mutationFn: (request: LoginRequest) => loginApi(request),
    onSuccess: (data) => {
      setLoginError(null);
      dispatch(setCredentials({ user: data.user, token: data.accessToken }));
    },
    onError: (error: unknown) => {
      if (axios.isAxiosError(error)) {
        const status = error.response?.status;
        const detail = error.response?.data?.detail as string | undefined;

        if (status === 423) {
          const lockedUntil = error.response?.data?.lockedUntil as string | undefined;
          setLoginError({
            type: 'account_locked',
            message: detail ?? 'Акаунт тимчасово заблоковано.',
            lockedUntil,
          });
        } else if (status === 401) {
          setLoginError({
            type: 'invalid_credentials',
            message: detail ?? 'Невірний email або пароль',
          });
        } else {
          setLoginError({ type: 'unknown', message: 'Помилка сервера. Спробуйте пізніше.' });
        }
      }
    },
  });

  return {
    login: mutation.mutateAsync,
    isPending: mutation.isPending,
    loginError,
    clearError: () => setLoginError(null),
  };
}
