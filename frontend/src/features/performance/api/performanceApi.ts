import { apiClient } from '@/shared/api/client';
import type {
  AssignMetricRequest,
  CreateCycleRequest,
  EmployeeMetric,
  EvaluationCycle,
  PerformanceRating,
  PerformanceReportResponse,
  RateMetricRequest,
} from '../types/performance.types';

export const fetchCycles = async (): Promise<EvaluationCycle[]> => {
  const { data } = await apiClient.get<EvaluationCycle[]>('/api/v1/performance/cycles');
  return data;
};

export const createCycle = async (request: CreateCycleRequest): Promise<EvaluationCycle> => {
  const { data } = await apiClient.post<EvaluationCycle>('/api/v1/performance/cycles', request);
  return data;
};

export const completeCycle = async (id: string): Promise<EvaluationCycle> => {
  const { data } = await apiClient.post<EvaluationCycle>(`/api/v1/performance/cycles/${id}/complete`);
  return data;
};

export const fetchMetricsForEmployee = async (
  employeeId: string,
  cycleId: string,
): Promise<EmployeeMetric[]> => {
  const { data } = await apiClient.get<EmployeeMetric[]>(
    `/api/v1/performance/metrics/employee/${employeeId}`,
    { params: { cycleId } },
  );
  return data;
};

export const assignMetric = async (request: AssignMetricRequest): Promise<EmployeeMetric> => {
  const { data } = await apiClient.post<EmployeeMetric>('/api/v1/performance/metrics', request);
  return data;
};

export const updateMetric = async (id: string, request: AssignMetricRequest): Promise<EmployeeMetric> => {
  const { data } = await apiClient.put<EmployeeMetric>(`/api/v1/performance/metrics/${id}`, request);
  return data;
};

export const deleteMetric = async (id: string): Promise<void> => {
  await apiClient.delete(`/api/v1/performance/metrics/${id}`);
};

export const saveDraftRating = async (request: RateMetricRequest): Promise<PerformanceRating> => {
  const { data } = await apiClient.post<PerformanceRating>('/api/v1/performance/ratings', request);
  return data;
};

export const finalizeRating = async (request: RateMetricRequest): Promise<PerformanceRating> => {
  const { data } = await apiClient.post<PerformanceRating>('/api/v1/performance/ratings/finalize', request);
  return data;
};

export const fetchRatingsForEmployee = async (employeeId: string): Promise<PerformanceRating[]> => {
  const { data } = await apiClient.get<PerformanceRating[]>(
    `/api/v1/performance/ratings/employee/${employeeId}`,
  );
  return data;
};

export const fetchMyRatings = async (): Promise<PerformanceRating[]> => {
  const { data } = await apiClient.get<PerformanceRating[]>('/api/v1/performance/ratings/my');
  return data;
};

export const fetchPerformanceReport = async (
  cycleId: string,
  departmentId?: string,
): Promise<PerformanceReportResponse> => {
  const { data } = await apiClient.get<PerformanceReportResponse>('/api/v1/performance/report', {
    params: { cycleId, ...(departmentId ? { departmentId } : {}) },
  });
  return data;
};
