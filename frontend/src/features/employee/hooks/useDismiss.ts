
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { dismissEmployee } from '../api/dismissApi';
import { EMPLOYEES_KEY } from './useEmployees';

export function useDismissEmployee(employeeId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: { dismissalDate: string; reason: string }) =>
      dismissEmployee(employeeId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY] });
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY, employeeId] });
    },
  });
}
