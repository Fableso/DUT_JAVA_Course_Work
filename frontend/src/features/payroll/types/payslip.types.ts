
export type PayrollStatus = 'DRAFT' | 'CONFIRMED';

export interface PayslipResponse {
  recordId: string;
  calculationId: string;
  year: number;
  month: number;
  calculationStatus: PayrollStatus;
  employeeNumber: string;
  fullName: string;
  departmentName: string | null;
  vacationDays: number;
  sickDays: number;
  grossAmount: number;
  incomeTax: number;
  militaryLevy: number;
  esvEmployer: number;
  netAmount: number;
}
