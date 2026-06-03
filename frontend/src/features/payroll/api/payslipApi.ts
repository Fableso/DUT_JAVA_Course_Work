
import { apiClient } from '@/shared/api/client';
import type { PayslipResponse } from '../types/payslip.types';

export const fetchMyPayslips = async (): Promise<PayslipResponse[]> => {
  const { data } = await apiClient.get<PayslipResponse[]>('/api/v1/payroll/payslips/my');
  return data;
};

export const fetchMyPayslip = async (recordId: string): Promise<PayslipResponse> => {
  const { data } = await apiClient.get<PayslipResponse>(`/api/v1/payroll/payslips/my/${recordId}`);
  return data;
};

export const downloadPayslipPdf = async (recordId: string): Promise<Blob> => {
  const { data } = await apiClient.get<Blob>(`/api/v1/payroll/payslips/my/${recordId}/pdf`, {
    responseType: 'blob',
  });
  return data;
};

export const fetchEmployeePayslips = async (employeeId: string): Promise<PayslipResponse[]> => {
  const { data } = await apiClient.get<PayslipResponse[]>(
    `/api/v1/payroll/payslips/employee/${employeeId}`,
  );
  return data;
};
