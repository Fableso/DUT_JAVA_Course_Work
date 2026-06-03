export interface SalaryRecordResponse {
  id: string;
  amount: number;
  effectiveDate: string;
  changedByEmail: string;
  createdAt: string;
}

export interface CurrentSalaryResponse {
  employeeId: string;
  currentAmount: number | null;
  currentEffectiveDate: string | null;
  history: SalaryRecordResponse[];
}

export interface SetSalaryRequest {
  amount: number;
  effectiveDate?: string;
}
