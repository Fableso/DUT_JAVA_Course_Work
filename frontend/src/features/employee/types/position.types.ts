
export interface Position {
  id: string;
  title: string;
  description: string | null;
  employeeCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface PositionRequest {
  title: string;
  description?: string;
}
