
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { createEmployee, fetchEmployee, fetchEmployees } from '../api/employeesApi';
import type { CreateEmployeeRequest } from '../types/employee.types';

export const EMPLOYEES_KEY = 'employees';

export function useEmployees(includeInactive = false) {
  return useQuery({
    queryKey: [EMPLOYEES_KEY, { includeInactive }],
    queryFn: () => fetchEmployees(includeInactive),
  });
}

export function useEmployee(id: string) {
  return useQuery({ queryKey: [EMPLOYEES_KEY, id], queryFn: () => fetchEmployee(id) });
}

export function useCreateEmployee() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: CreateEmployeeRequest) => createEmployee(request),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY] }),
  });
}
