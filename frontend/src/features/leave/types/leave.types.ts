
export type LeaveType = 'VACATION' | 'SICK_LEAVE';
export type LeaveStatus = 'PENDING' | 'APPROVED_BY_MANAGER' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface LeaveRequest {
  id: string;
  employeeId: string;
  employeeFullName: string;
  departmentName: string | null;
  type: LeaveType;
  startDate: string;
  endDate: string;
  daysCount: number;
  status: LeaveStatus;
  rejectionReason?: string | null;
  createdAt: string;
}

export interface LeaveBalance {
  employeeId: string;
  year: number;
  totalDays: number;
  usedDays: number;
  remainingDays: number;
}

export interface SubmitLeaveRequest {
  type: LeaveType;
  startDate: string;
  endDate: string;
}

export interface RejectLeaveRequest {
  reason: string;
}

export interface AdjustBalanceRequest {
  delta: number;
  reason: string;
}

export interface CalendarEvent {
  employeeId: string;
  fullName: string;
  type: LeaveType;
  startDate: string;
  endDate: string;
}
