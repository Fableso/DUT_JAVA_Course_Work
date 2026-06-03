import { apiClient } from '@/shared/api/client';
import type { CurrentSalaryResponse, SalaryRecordResponse, SetSalaryRequest } from '../types/salary.types';

export const fetchSalary = async (employeeId: string): Promise<CurrentSalaryResponse> => {
  const { data } = await apiClient.get<CurrentSalaryResponse>(`/api/v1/employees/${employeeId}/salary`);
  return data;
};

export const setSalary = async (employeeId: string, request: SetSalaryRequest): Promise<SalaryRecordResponse> => {
  const { data } = await apiClient.post<SalaryRecordResponse>(`/api/v1/employees/${employeeId}/salary`, request);
  return data;
};
