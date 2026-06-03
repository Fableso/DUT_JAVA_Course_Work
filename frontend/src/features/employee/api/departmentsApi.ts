
import { apiClient } from '@/shared/api/client';
import type { Department, DepartmentRequest } from '../types/department.types';

export const fetchDepartments = async (): Promise<Department[]> => {
  const { data } = await apiClient.get<Department[]>('/api/v1/departments');
  return data;
};

export const fetchDepartment = async (id: string): Promise<Department> => {
  const { data } = await apiClient.get<Department>(`/api/v1/departments/${id}`);
  return data;
};

export const createDepartment = async (request: DepartmentRequest): Promise<Department> => {
  const { data } = await apiClient.post<Department>('/api/v1/departments', request);
  return data;
};

export const updateDepartment = async (id: string, request: DepartmentRequest): Promise<Department> => {
  const { data } = await apiClient.put<Department>(`/api/v1/departments/${id}`, request);
  return data;
};

export const deleteDepartment = async (id: string): Promise<void> => {
  await apiClient.delete(`/api/v1/departments/${id}`);
};
