import { apiClient } from '@/shared/api/client';
import type { UpdateEmployeeRequest, UpdateContactsRequest, ChangeHistoryRecord } from '../types/employee-profile.types';
import type { Employee } from '../types/employee.types';

export const updateEmployee = async (id: string, request: UpdateEmployeeRequest): Promise<Employee> => {
  const { data } = await apiClient.put<Employee>(`/api/v1/employees/${id}`, request);
  return data;
};

export const updateEmployeeContacts = async (id: string, request: UpdateContactsRequest): Promise<Employee> => {
  const { data } = await apiClient.patch<Employee>(`/api/v1/employees/${id}/contacts`, request);
  return data;
};

export const fetchEmployeeHistory = async (id: string): Promise<ChangeHistoryRecord[]> => {
  const { data } = await apiClient.get<ChangeHistoryRecord[]>(`/api/v1/employees/${id}/history`);
  return data;
};
