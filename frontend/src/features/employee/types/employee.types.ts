
export type EmploymentType = 'FULL_TIME' | 'PART_TIME';
export type Gender = 'MALE' | 'FEMALE' | 'OTHER';

export interface Employee {
  id: string;
  userId: string | null;
  employeeNumber: string;
  firstName: string;
  lastName: string;
  middleName: string | null;
  fullName: string;
  dateOfBirth: string;
  gender: Gender | null;
  email: string;
  phone: string;
  address: string | null;
  taxId: string;
  passportNumber: string;
  departmentId: string;
  departmentName: string | null;
  positionId: string;
  positionTitle: string | null;
  hireDate: string;
  employmentType: EmploymentType;
  salary: number | null;
  active: boolean;
  dismissalDate: string | null;
  dismissalReason: string | null;
  createdAt: string;
}

export interface CreateEmployeeRequest {
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: string;
  gender?: Gender;
  email: string;
  phone: string;
  address?: string;
  taxId: string;
  passportNumber: string;
  departmentId: string;
  positionId: string;
  hireDate: string;
  employmentType: EmploymentType;
  salary?: number;
}
