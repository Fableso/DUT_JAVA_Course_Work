
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  confirmPayment,
  downloadPayrollPdf,
  fetchCalculationById,
  fetchCalculationRecords,
  fetchCalculations,
  runCalculation,
} from '../api/payrollCalculationApi';
import type { RunCalculationRequest } from '../types/payrollCalculation.types';

export function useCalculations() {
  return useQuery({
    queryKey: ['payroll-calculations'],
    queryFn: fetchCalculations,
  });
}

export function useCalculationById(id: string) {
  return useQuery({
    queryKey: ['payroll-calculation', id],
    queryFn: () => fetchCalculationById(id),
    enabled: !!id,
  });
}

export function useCalculationRecords(id: string, departmentId?: string) {
  return useQuery({
    queryKey: ['payroll-records', id, departmentId ?? null],
    queryFn: () => fetchCalculationRecords(id, departmentId),
    enabled: !!id,
  });
}

export function useRunCalculation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: RunCalculationRequest) => runCalculation(request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['payroll-calculations'] });
    },
  });
}

export function useConfirmPayment() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => confirmPayment(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['payroll-calculations'] });
    },
  });
}

export function useDownloadPdf() {
  return useMutation({
    mutationFn: async ({ id, filename }: { id: string; filename: string }) => {
      const blob = await downloadPayrollPdf(id);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      URL.revokeObjectURL(url);
    },
  });
}
