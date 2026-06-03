

import { apiClient } from '@/shared/api/client';
import type { LoginRequest, LoginResponse, ChangePasswordRequest } from '../types/auth.types';

export const loginApi = async (request: LoginRequest): Promise<LoginResponse> => {
  const { data } = await apiClient.post<LoginResponse>('/api/v1/auth/login', request);
  return data;
};

export const changePasswordApi = async (request: ChangePasswordRequest): Promise<void> => {
  await apiClient.post('/api/v1/auth/change-password', request);
};

export const logoutApi = async (): Promise<void> => {
  await apiClient.post('/api/v1/auth/logout');
};
