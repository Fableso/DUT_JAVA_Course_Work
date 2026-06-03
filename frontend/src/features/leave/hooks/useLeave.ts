
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { accrueForYear, adjustBalance, approveByHr, approveByManager, cancelLeave, fetchAllLeaves, fetchCalendar, fetchEmployeeBalance, fetchMyBalance, fetchMyLeaves, fetchPendingLeaves, rejectLeave, submitLeave } from '../api/leaveApi';
import type { AdjustBalanceRequest, SubmitLeaveRequest } from '../types/leave.types';

const MY_LEAVES_KEY = ['my-leaves'] as const;
const PENDING_LEAVES_KEY = ['pending-leaves'] as const;
const ALL_LEAVES_KEY = ['all-leaves'] as const;

export function useMyLeaves() { return useQuery({ queryKey: MY_LEAVES_KEY, queryFn: fetchMyLeaves }); }
export function useAllLeaves() { return useQuery({ queryKey: ALL_LEAVES_KEY, queryFn: fetchAllLeaves }); }
export function usePendingLeaves() { return useQuery({ queryKey: PENDING_LEAVES_KEY, queryFn: fetchPendingLeaves }); }
export function useMyBalance(year: number) { return useQuery({ queryKey: ['my-balance', year], queryFn: () => fetchMyBalance(year) }); }
export function useEmployeeBalance(employeeId: string, year: number, enabled = true) { return useQuery({ queryKey: ['employee-balance', employeeId, year], queryFn: () => fetchEmployeeBalance(employeeId, year), enabled }); }
export function useLeaveCalendar(departmentId: string | undefined, year: number, month: number) { return useQuery({ queryKey: ['leave-calendar', departmentId ?? 'all', year, month], queryFn: () => fetchCalendar(departmentId, year, month) }); }

export function useSubmitLeave() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: (request: SubmitLeaveRequest) => submitLeave(request), onSuccess: () => { queryClient.invalidateQueries({ queryKey: MY_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: PENDING_LEAVES_KEY }); } });
}
export function useCancelLeave() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: (id: string) => cancelLeave(id), onSuccess: () => { queryClient.invalidateQueries({ queryKey: MY_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ALL_LEAVES_KEY }); } });
}
export function useApproveByManager() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: (id: string) => approveByManager(id), onSuccess: () => { queryClient.invalidateQueries({ queryKey: PENDING_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ALL_LEAVES_KEY }); } });
}
export function useApproveByHr() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: (id: string) => approveByHr(id), onSuccess: () => { queryClient.invalidateQueries({ queryKey: PENDING_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ALL_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ['my-balance'] }); queryClient.invalidateQueries({ queryKey: ['employee-balance'] }); queryClient.invalidateQueries({ queryKey: ['leave-calendar'] }); } });
}
export function useRejectLeave() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: ({ id, reason }: { id: string; reason: string }) => rejectLeave(id, reason), onSuccess: () => { queryClient.invalidateQueries({ queryKey: PENDING_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: MY_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ALL_LEAVES_KEY }); queryClient.invalidateQueries({ queryKey: ['leave-calendar'] }); } });
}
export function useAdjustBalance() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: ({ employeeId, request, year }: { employeeId: string; request: AdjustBalanceRequest; year: number }) => adjustBalance(employeeId, request, year), onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['employee-balance'] }); queryClient.invalidateQueries({ queryKey: ['my-balance'] }); } });
}
export function useAccrueForYear() {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: (year: number) => accrueForYear(year), onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['employee-balance'] }); queryClient.invalidateQueries({ queryKey: ['my-balance'] }); } });
}
