import React, { useState } from 'react';
import { useDeleteDepartment, useDepartments, useCreateDepartment, useUpdateDepartment } from '../hooks/useDepartments';
import { DepartmentModal } from '../components/DepartmentModal';
import type { Department, DepartmentRequest } from '../types/department.types';

export const DepartmentsPage: React.FC = () => {
  const { data: departments, isLoading, isError } = useDepartments();
  const createDepartment = useCreateDepartment();
  const updateDepartment = useUpdateDepartment();
  const deleteDepartment = useDeleteDepartment();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Department | null>(null);
  const [modalError, setModalError] = useState<string | null>(null);
  const [deleteConfirmId, setDeleteConfirmId] = useState<string | null>(null);

  const openCreate = () => {
    setEditing(null);
    setModalError(null);
    setModalOpen(true);
  };

  const openEdit = (dept: Department) => {
    setEditing(dept);
    setModalError(null);
    setModalOpen(true);
  };

  const closeModal = () => {
    setModalOpen(false);
    setEditing(null);
    setModalError(null);
  };

  const handleSubmit = async (data: DepartmentRequest) => {
    setModalError(null);
    try {
      if (editing) {
        await updateDepartment.mutateAsync({ id: editing.id, request: data });
      } else {
        await createDepartment.mutateAsync(data);
      }
      closeModal();
    } catch (err: unknown) {
      const msg = extractErrorMessage(err);
      setModalError(msg);
    }
  };

  const handleDelete = async (id: string) => {
    try {
      await deleteDepartment.mutateAsync(id);
    } catch (err: unknown) {
      alert(extractErrorMessage(err));
    } finally {
      setDeleteConfirmId(null);
    }
  };

  if (isLoading) {
    return (
      <div className="flex min-h-[400px] items-center justify-center" aria-busy="true" aria-label="Loading departments">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-primary-600 border-t-transparent" />
      </div>
    );
  }

  if (isError) {
    return (
      <div role="alert" className="m-8 rounded-lg bg-red-50 border border-red-200 p-6 text-center text-red-700">
        Failed to load departments. Please refresh the page.
      </div>
    );
  }

  return (
    <div className="p-6 md:p-8 max-w-6xl mx-auto">
      {/* Page header */}
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Departments</h1>
          <p className="mt-1 text-sm text-gray-500">
            Manage your organisation structure
          </p>
        </div>
        <button
          onClick={openCreate}
          className="rounded-lg bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2"
          aria-label="Create new department"
        >
          + New Department
        </button>
      </div>

      {/* Empty state */}
      {departments?.length === 0 && (
        <div className="flex flex-col items-center justify-center rounded-xl border-2 border-dashed border-gray-200 py-16 text-center">
          <span className="text-4xl mb-4" aria-hidden="true">🏢</span>
          <h2 className="text-lg font-semibold text-gray-900">No departments yet</h2>
          <p className="mt-1 text-sm text-gray-500 max-w-xs">
            Create your first department to start structuring your organisation
          </p>
          <button
            onClick={openCreate}
            className="mt-4 rounded-lg bg-primary-600 px-4 py-2 text-sm font-semibold text-white hover:bg-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-500"
          >
            Create Department
          </button>
        </div>
      )}

      {/* Table */}
      {departments && departments.length > 0 && (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-sm" aria-label="Departments table">
            <thead className="bg-gray-50 text-left text-xs font-semibold uppercase tracking-wider text-gray-500">
              <tr>
                <th className="px-6 py-3">Name</th>
                <th className="px-6 py-3 hidden md:table-cell">Description</th>
                <th className="px-6 py-3 hidden lg:table-cell">Manager</th>
                <th className="px-6 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {departments.map((dept) => (
                <tr key={dept.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-6 py-4 font-medium text-gray-900">{dept.name}</td>
                  <td className="px-6 py-4 text-gray-500 hidden md:table-cell max-w-xs truncate">
                    {dept.description ?? '—'}
                  </td>
                  <td className="px-6 py-4 text-gray-500 hidden lg:table-cell">
                    {dept.managerName ?? '—'}
                  </td>
                  <td className="px-6 py-4 text-right">
                    <div className="flex justify-end gap-2">
                      <button
                        onClick={() => openEdit(dept)}
                        className="rounded px-3 py-1.5 text-xs font-medium text-primary-600 hover:bg-primary-50 focus:outline-none focus:ring-2 focus:ring-primary-500"
                        aria-label={`Edit department ${dept.name}`}
                      >
                        Edit
                      </button>
                      {deleteConfirmId === dept.id ? (
                        <span className="flex gap-1">
                          <button
                            onClick={() => handleDelete(dept.id)}
                            disabled={deleteDepartment.isPending}
                            className="rounded px-3 py-1.5 text-xs font-medium text-white bg-red-600 hover:bg-red-700 disabled:opacity-60 focus:outline-none focus:ring-2 focus:ring-red-500"
                            aria-label={`Confirm delete department ${dept.name}`}
                          >
                            {deleteDepartment.isPending ? '...' : 'Yes'}
                          </button>
                          <button
                            onClick={() => setDeleteConfirmId(null)}
                            className="rounded px-3 py-1.5 text-xs font-medium text-gray-600 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-400"
                          >
                            No
                          </button>
                        </span>
                      ) : (
                        <button
                          onClick={() => setDeleteConfirmId(dept.id)}
                          className="rounded px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50 focus:outline-none focus:ring-2 focus:ring-red-500"
                          aria-label={`Delete department ${dept.name}`}
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Modal */}
      <DepartmentModal
        isOpen={modalOpen}
        onClose={closeModal}
        onSubmit={handleSubmit}
        isSubmitting={createDepartment.isPending || updateDepartment.isPending}
        department={editing}
        error={modalError}
      />
    </div>
  );
};

function extractErrorMessage(err: unknown): string {
  if (
    err &&
    typeof err === 'object' &&
    'response' in err &&
    err.response &&
    typeof err.response === 'object' &&
    'data' in err.response &&
    err.response.data &&
    typeof err.response.data === 'object' &&
    'detail' in err.response.data
  ) {
    return String((err.response.data as { detail: unknown }).detail);
  }
  return 'An error occurred. Please try again.';
}
