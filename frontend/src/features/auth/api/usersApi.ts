import { apiClient } from '@/shared/api/client';
import type { Role } from '@/features/auth/types/auth.types';

export interface UserResponse {
  id: string;
  email: string;
  role: Role;
  active: boolean;
  mustChangePassword: boolean;
  createdAt: string;
}

export interface CreateUserRequest {
  email: string;
  password: string;
  role: Role;
}

export const fetchUsers = async (role?: Role, active?: boolean): Promise<UserResponse[]> => {
  const params = {
    ...(role ? { role } : {}),
    ...(typeof active === 'boolean' ? { active } : {}),
  };
  const { data } = await apiClient.get<UserResponse[]>('/api/v1/users', {
    params: Object.keys(params).length > 0 ? params : undefined,
  });
  return data;
};

export const createUser = async (request: CreateUserRequest): Promise<UserResponse> => {
  const { data } = await apiClient.post<UserResponse>('/api/v1/users', request);
  return data;
};

export const updateUserRole = async (id: string, role: Role): Promise<UserResponse> => {
  const { data } = await apiClient.patch<UserResponse>(`/api/v1/users/${id}`, { role });
  return data;
};

export const deactivateUser = async (id: string): Promise<void> => {
  await apiClient.delete(`/api/v1/users/${id}`);
};

export const activateUser = async (id: string): Promise<void> => {
  await apiClient.post(`/api/v1/users/${id}/activate`);
};
