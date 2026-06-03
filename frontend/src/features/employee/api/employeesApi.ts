
import { apiClient } from '@/shared/api/client';
import type { CreateEmployeeRequest, Employee } from '../types/employee.types';

export const fetchEmployees = async (includeInactive = false): Promise<Employee[]> => {
  const { data } = await apiClient.get<Employee[]>('/api/v1/employees', {
    params: includeInactive ? { includeInactive: true } : undefined,
  });
  return data;
};

export const fetchEmployee = async (id: string): Promise<Employee> => {
  const { data } = await apiClient.get<Employee>(`/api/v1/employees/${id}`);
  return data;
};

export const createEmployee = async (request: CreateEmployeeRequest): Promise<Employee> => {
  const { data } = await apiClient.post<Employee>('/api/v1/employees', request);
  return data;
};
