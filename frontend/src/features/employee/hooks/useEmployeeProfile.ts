import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { updateEmployee, updateEmployeeContacts, fetchEmployeeHistory } from '../api/employeeProfileApi';
import { EMPLOYEES_KEY } from './useEmployees';
import type { UpdateContactsRequest, UpdateEmployeeRequest } from '../types/employee-profile.types';

export function useUpdateEmployee(id: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: UpdateEmployeeRequest) => updateEmployee(id, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY] });
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY, id] });
    },
  });
}

export function useUpdateContacts(id: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: UpdateContactsRequest) => updateEmployeeContacts(id, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: [EMPLOYEES_KEY, id] });
    },
  });
}

export function useEmployeeHistory(id: string) {
  return useQuery({
    queryKey: [EMPLOYEES_KEY, id, 'history'],
    queryFn: () => fetchEmployeeHistory(id),
  });
}
