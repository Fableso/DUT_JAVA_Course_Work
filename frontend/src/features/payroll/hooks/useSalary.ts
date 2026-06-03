import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { fetchSalary, setSalary } from '../api/salaryApi';
import type { SetSalaryRequest } from '../types/salary.types';

export function useSalary(employeeId: string) {
  return useQuery({
    queryKey: ['salary', employeeId],
    queryFn: () => fetchSalary(employeeId),
    enabled: !!employeeId,
  });
}

export function useSetSalary(employeeId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: SetSalaryRequest) => setSalary(employeeId, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['salary', employeeId] });
      queryClient.invalidateQueries({ queryKey: ['employees'] });
      queryClient.invalidateQueries({ queryKey: ['employee', employeeId] });
    },
  });
}
