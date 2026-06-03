
export type PayrollStatus = 'DRAFT' | 'CONFIRMED';

export interface CalculationSummaryResponse {
  id: string;
  year: number;
  month: number;
  status: PayrollStatus;
  calculatedBy: string | null;
  calculatedAt: string;
  employeeCount: number;
  skippedCount: number;
  totalGross: number;
  totalNet: number;
}

export interface PayrollRecordResponse {
  id: string;
  employeeId: string;
  employeeNumber: string;
  fullName: string;
  departmentId: string | null;
  departmentName: string | null;
  vacationDays: number;
  sickDays: number;
  grossAmount: number;
  incomeTax: number;
  militaryLevy: number;
  esvEmployer: number;
  netAmount: number;
}

export interface RunCalculationRequest {
  year: number;
  month: number;
}
