
import { apiClient } from '@/shared/api/client';
import type { Employee } from '../types/employee.types';
import type { DismissRequest } from '../types/dismiss.types';

export const dismissEmployee = async (id: string, request: DismissRequest): Promise<Employee> => {
  const { data } = await apiClient.post<Employee>(`/api/v1/employees/${id}/dismiss`, request);
  return data;
};

export const fetchEmployees = async (includeInactive = false): Promise<Employee[]> => {
  const { data } = await apiClient.get<Employee[]>('/api/v1/employees', {
    params: { includeInactive },
  });
  return data;
};
