
import { apiClient } from '@/shared/api/client';
import type { AdjustBalanceRequest, CalendarEvent, LeaveBalance, LeaveRequest, RejectLeaveRequest, SubmitLeaveRequest } from '../types/leave.types';

export const fetchMyLeaves = async (): Promise<LeaveRequest[]> => (await apiClient.get('/api/v1/leave/requests/my')).data;
export const fetchAllLeaves = async (): Promise<LeaveRequest[]> => (await apiClient.get('/api/v1/leave/requests')).data;
export const submitLeave = async (request: SubmitLeaveRequest): Promise<LeaveRequest> => (await apiClient.post('/api/v1/leave/requests', request)).data;
export const cancelLeave = async (id: string): Promise<void> => { await apiClient.post(`/api/v1/leave/requests/${id}/cancel`); };
export const fetchPendingLeaves = async (): Promise<LeaveRequest[]> => (await apiClient.get('/api/v1/leave/requests/pending')).data;
export const approveByManager = async (id: string): Promise<LeaveRequest> => (await apiClient.post(`/api/v1/leave/requests/${id}/approve-manager`)).data;
export const approveByHr = async (id: string): Promise<LeaveRequest> => (await apiClient.post(`/api/v1/leave/requests/${id}/approve-hr`)).data;
export const rejectLeave = async (id: string, reason: string): Promise<LeaveRequest> => {
  const payload: RejectLeaveRequest = { reason };
  return (await apiClient.post(`/api/v1/leave/requests/${id}/reject`, payload)).data;
};
export const fetchMyBalance = async (year: number): Promise<LeaveBalance> => (await apiClient.get('/api/v1/leave/balances/my', { params: { year } })).data;
export const fetchEmployeeBalance = async (employeeId: string, year: number): Promise<LeaveBalance> => (await apiClient.get(`/api/v1/leave/balances/${employeeId}`, { params: { year } })).data;
export const adjustBalance = async (employeeId: string, request: AdjustBalanceRequest, year: number): Promise<LeaveBalance> => (await apiClient.post(`/api/v1/leave/balances/${employeeId}/adjust`, request, { params: { year } })).data;
export const accrueForYear = async (year: number): Promise<void> => { await apiClient.post('/api/v1/leave/balances/accrue', null, { params: { year } }); };
export const fetchCalendar = async (departmentId: string | undefined, year: number, month: number): Promise<CalendarEvent[]> => (await apiClient.get('/api/v1/leave/calendar', { params: { departmentId, year, month } })).data;
