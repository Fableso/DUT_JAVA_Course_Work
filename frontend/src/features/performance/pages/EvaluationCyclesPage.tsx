import React, { useState } from 'react';
import { useCycles, useCreateCycle, useCompleteCycle } from '../hooks/usePerformance';
import type { CreateCycleRequest, CycleType } from '../types/performance.types';

export const EvaluationCyclesPage: React.FC = () => {
  const { data: cycles = [], isLoading } = useCycles();
  const createMutation = useCreateCycle();
  const completeMutation = useCompleteCycle();

  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState<CreateCycleRequest>({
    name: '',
    type: 'KPI',
    startDate: '',
    endDate: '',
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await createMutation.mutateAsync(form);
    setShowForm(false);
    setForm({ name: '', type: 'KPI', startDate: '', endDate: '' });
  };

  if (isLoading) return <div className="p-8">Loading...</div>;

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Evaluation Cycles</h1>
        <button
          onClick={() => setShowForm(!showForm)}
          className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
        >
          New Cycle
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-lg font-semibold">Create Evaluation Cycle</h2>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label htmlFor="cycle-name" className="block text-sm font-medium text-gray-700">Name</label>
              <input
                id="cycle-name"
                type="text"
                required
                value={form.name}
                onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label htmlFor="cycle-type" className="block text-sm font-medium text-gray-700">Type</label>
              <select
                id="cycle-type"
                value={form.type}
                onChange={e => setForm(f => ({ ...f, type: e.target.value as CycleType }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              >
                <option value="KPI">KPI</option>
                <option value="OKR">OKR</option>
              </select>
            </div>
            <div>
              <label htmlFor="cycle-start" className="block text-sm font-medium text-gray-700">Start Date</label>
              <input
                id="cycle-start"
                type="date"
                required
                value={form.startDate}
                onChange={e => setForm(f => ({ ...f, startDate: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label htmlFor="cycle-end" className="block text-sm font-medium text-gray-700">End Date</label>
              <input
                id="cycle-end"
                type="date"
                required
                value={form.endDate}
                onChange={e => setForm(f => ({ ...f, endDate: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
          </div>
          <div className="mt-4 flex gap-3">
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {createMutation.isPending ? 'Creating...' : 'Create'}
            </button>
            <button
              type="button"
              onClick={() => setShowForm(false)}
              className="rounded-md border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      <div className="overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              {['Name', 'Type', 'Start Date', 'End Date', 'Status', 'Actions'].map(h => (
                <th key={h} className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200 bg-white">
            {cycles.map(cycle => (
              <tr key={cycle.id}>
                <td className="px-6 py-4 text-sm font-medium text-gray-900">{cycle.name}</td>
                <td className="px-6 py-4 text-sm text-gray-500">{cycle.type}</td>
                <td className="px-6 py-4 text-sm text-gray-500">{cycle.startDate}</td>
                <td className="px-6 py-4 text-sm text-gray-500">{cycle.endDate}</td>
                <td className="px-6 py-4">
                  <span className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                    cycle.status === 'ACTIVE' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                  }`}>
                    {cycle.status}
                  </span>
                </td>
                <td className="px-6 py-4 text-sm">
                  {cycle.status === 'ACTIVE' && (
                    <button
                      onClick={() => completeMutation.mutate(cycle.id)}
                      disabled={completeMutation.isPending}
                      className="text-indigo-600 hover:text-indigo-900 disabled:opacity-50"
                    >
                      Complete
                    </button>
                  )}
                </td>
              </tr>
            ))}
            {cycles.length === 0 && (
              <tr>
                <td colSpan={6} className="px-6 py-8 text-center text-sm text-gray-500">No evaluation cycles found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
