import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  activateUser,
  createUser,
  deactivateUser,
  fetchUsers,
  updateUserRole,
} from '@/features/auth/api/usersApi';
import type { CreateUserRequest } from '@/features/auth/api/usersApi';
import type { Role } from '@/features/auth/types/auth.types';

export const USERS_QUERY_KEY = ['users'] as const;

export function useUsers(role?: Role, active?: boolean) {
  return useQuery({
    queryKey: [...USERS_QUERY_KEY, role ?? 'ALL', typeof active === 'boolean' ? active : 'all'],
    queryFn: () => fetchUsers(role, active),
  });
}

export function useCreateUser() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: CreateUserRequest) => createUser(request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}

export function useUpdateUserRole() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, role }: { id: string; role: Role }) => updateUserRole(id, role),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}

export function useDeactivateUser() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => deactivateUser(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}

export function useActivateUser() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => activateUser(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}
