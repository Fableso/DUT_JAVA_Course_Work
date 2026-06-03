
import { apiClient } from '@/shared/api/client';
import type { Position, PositionRequest } from '../types/position.types';

export const fetchPositions = async (): Promise<Position[]> => {
  const { data } = await apiClient.get<Position[]>('/api/v1/positions');
  return data;
};

export const createPosition = async (request: PositionRequest): Promise<Position> => {
  const { data } = await apiClient.post<Position>('/api/v1/positions', request);
  return data;
};

export const updatePosition = async (id: string, request: PositionRequest): Promise<Position> => {
  const { data } = await apiClient.put<Position>(`/api/v1/positions/${id}`, request);
  return data;
};

export const deletePosition = async (id: string): Promise<void> => {
  await apiClient.delete(`/api/v1/positions/${id}`);
};
