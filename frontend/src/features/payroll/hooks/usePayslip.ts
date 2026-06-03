
import { useMutation, useQuery } from '@tanstack/react-query';
import {
  downloadPayslipPdf,
  fetchEmployeePayslips,
  fetchMyPayslips,
} from '../api/payslipApi';

export function useMyPayslips() {
  return useQuery({
    queryKey: ['payslips', 'my'],
    queryFn: fetchMyPayslips,
  });
}

export function useEmployeePayslips(employeeId: string | undefined) {
  return useQuery({
    queryKey: ['payslips', 'employee', employeeId],
    queryFn: () => fetchEmployeePayslips(employeeId!),
    enabled: !!employeeId,
  });
}

export function useDownloadPayslipPdf() {
  return useMutation({
    mutationFn: (recordId: string) => downloadPayslipPdf(recordId),
    onSuccess: (blob, recordId) => {
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `payslip-${recordId}.pdf`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    },
  });
}
