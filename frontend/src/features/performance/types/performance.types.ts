export type CycleType = 'KPI' | 'OKR';
export type CycleStatus = 'ACTIVE' | 'COMPLETED';
export type RatingStatus = 'DRAFT' | 'FINALIZED';

export interface EvaluationCycle {
  id: string;
  name: string;
  type: CycleType;
  startDate: string;
  endDate: string;
  status: CycleStatus;
  createdAt: string;
}

export interface CreateCycleRequest {
  name: string;
  type: CycleType;
  startDate: string;
  endDate: string;
}

export interface EmployeeMetric {
  id: string;
  cycleId: string;
  employeeId: string;
  name: string;
  description?: string;
  weight: number;
  objective?: string;
  keyResults: string[];
  createdAt: string;
}

export interface AssignMetricRequest {
  cycleId: string;
  employeeId: string;
  name: string;
  description?: string;
  weight: number;
  objective?: string;
  keyResults?: string[];
}

export interface PerformanceRating {
  id: string;
  metricId: string;
  employeeId: string;
  score?: number;
  comment?: string;
  status: RatingStatus;
  ratedByEmployeeId?: string;
  metricName: string;
  weight: number;
  updatedAt: string;
}

export interface RateMetricRequest {
  metricId: string;
  score: number;
  comment?: string;
}

export interface PerformanceReportEntry {
  employeeId: string;
  fullName: string;
  departmentName: string;
  positionName: string;
  weightedScore?: number;
  ratingStatus: string;
}

export interface PerformanceReportResponse {
  entries: PerformanceReportEntry[];
  departmentAverage?: number;
  companyAverage?: number;
}
