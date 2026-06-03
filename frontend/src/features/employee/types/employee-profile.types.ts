import type { EmploymentType } from './employee.types';

export interface UpdateEmployeeRequest {
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: string;
  gender?: string;
  phone: string;
  address?: string;
  departmentId: string;
  positionId: string;
  hireDate: string;
  employmentType: EmploymentType;
}

export interface UpdateContactsRequest {
  phone: string;
  address?: string;
}

export interface ChangeHistoryRecord {
  id: string;
  fieldName: string;
  oldValue: string | null;
  newValue: string | null;
  oldLabel: string | null;
  newLabel: string | null;
  changedByEmail: string;
  changedAt: string;
}
