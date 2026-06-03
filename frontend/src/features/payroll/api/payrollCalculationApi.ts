
import { apiClient } from '@/shared/api/client';
import type {
  CalculationSummaryResponse,
  PayrollRecordResponse,
  RunCalculationRequest,
} from '../types/payrollCalculation.types';

export const runCalculation = async (
  request: RunCalculationRequest,
): Promise<CalculationSummaryResponse> => {
  const { data } = await apiClient.post<CalculationSummaryResponse>(
    '/api/v1/payroll/calculations',
    request,
  );
  return data;
};

export const fetchCalculations = async (): Promise<CalculationSummaryResponse[]> => {
  const { data } = await apiClient.get<CalculationSummaryResponse[]>('/api/v1/payroll/calculations');
  return data;
};

export const fetchCalculationById = async (id: string): Promise<CalculationSummaryResponse> => {
  const { data } = await apiClient.get<CalculationSummaryResponse>(`/api/v1/payroll/calculations/${id}`);
  return data;
};

export const fetchCalculationRecords = async (
  id: string,
  departmentId?: string,
): Promise<PayrollRecordResponse[]> => {
  const params = departmentId ? { departmentId } : undefined;
  const { data } = await apiClient.get<PayrollRecordResponse[]>(
    `/api/v1/payroll/calculations/${id}/records`,
    { params },
  );
  return data;
};

export const confirmPayment = async (id: string): Promise<CalculationSummaryResponse> => {
  const { data } = await apiClient.post<CalculationSummaryResponse>(
    `/api/v1/payroll/calculations/${id}/confirm`,
  );
  return data;
};

export const downloadPayrollPdf = async (id: string): Promise<Blob> => {
  const { data } = await apiClient.get<Blob>(
    `/api/v1/payroll/calculations/${id}/pdf`,
    { responseType: 'blob' },
  );
  return data;
};
