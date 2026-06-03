

export type Role =
  | 'ADMIN'
  | 'HR_MANAGER'
  | 'EMPLOYEE'
  | 'DEPT_MANAGER'
  | 'ACCOUNTANT';

export interface AuthUser {
  id: string;
  email: string;
  role: Role;
  mustChangePassword: boolean;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface AuthState {
  user: AuthUser | null;
  token: string | null;
  isAuthenticated: boolean;
}
