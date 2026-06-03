import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  assignMetric,
  completeCycle,
  createCycle,
  deleteMetric,
  fetchCycles,
  fetchMetricsForEmployee,
  fetchMyRatings,
  fetchPerformanceReport,
  fetchRatingsForEmployee,
  finalizeRating,
  saveDraftRating,
  updateMetric,
} from '../api/performanceApi';
import type { AssignMetricRequest, CreateCycleRequest, RateMetricRequest } from '../types/performance.types';

export const useCycles = () =>
  useQuery({ queryKey: ['performance-cycles'], queryFn: fetchCycles });

export const useCreateCycle = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (req: CreateCycleRequest) => createCycle(req),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-cycles'] }),
  });
};

export const useCompleteCycle = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => completeCycle(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-cycles'] }),
  });
};

export const useEmployeeMetrics = (employeeId: string, cycleId: string, enabled = true) =>
  useQuery({
    queryKey: ['performance-metrics', employeeId, cycleId],
    queryFn: () => fetchMetricsForEmployee(employeeId, cycleId),
    enabled: enabled && !!employeeId && !!cycleId,
  });

export const useAssignMetric = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (req: AssignMetricRequest) => assignMetric(req),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-metrics'] }),
  });
};

export const useUpdateMetric = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, req }: { id: string; req: AssignMetricRequest }) => updateMetric(id, req),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-metrics'] }),
  });
};

export const useDeleteMetric = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => deleteMetric(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-metrics'] }),
  });
};

export const useSaveDraftRating = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (req: RateMetricRequest) => saveDraftRating(req),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-ratings'] }),
  });
};

export const useFinalizeRating = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (req: RateMetricRequest) => finalizeRating(req),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['performance-ratings'] }),
  });
};

export const useRatingsForEmployee = (employeeId: string, enabled = true) =>
  useQuery({
    queryKey: ['performance-ratings', employeeId],
    queryFn: () => fetchRatingsForEmployee(employeeId),
    enabled: enabled && !!employeeId,
  });

export const useMyRatings = () =>
  useQuery({ queryKey: ['performance-my-ratings'], queryFn: fetchMyRatings });

export const usePerformanceReport = (cycleId: string, departmentId?: string, enabled = true) =>
  useQuery({
    queryKey: ['performance-report', cycleId, departmentId],
    queryFn: () => fetchPerformanceReport(cycleId, departmentId),
    enabled: enabled && !!cycleId,
  });
