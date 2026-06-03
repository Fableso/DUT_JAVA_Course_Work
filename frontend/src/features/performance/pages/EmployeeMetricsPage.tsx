import React, { useState } from 'react';
import { useCycles, useEmployeeMetrics, useAssignMetric, useDeleteMetric } from '../hooks/usePerformance';
import type { AssignMetricRequest } from '../types/performance.types';

export const EmployeeMetricsPage: React.FC = () => {
  const { data: cycles = [] } = useCycles();
  const [selectedCycleId, setSelectedCycleId] = useState('');
  const [selectedEmployeeId, setSelectedEmployeeId] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [keyResultInput, setKeyResultInput] = useState('');
  const [form, setForm] = useState<Partial<AssignMetricRequest>>({
    name: '',
    description: '',
    weight: 10,
    objective: '',
    keyResults: [],
  });

  const { data: metrics = [], isLoading } = useEmployeeMetrics(
    selectedEmployeeId,
    selectedCycleId,
    !!selectedCycleId && !!selectedEmployeeId,
  );
  const assignMutation = useAssignMetric();
  const deleteMutation = useDeleteMetric();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCycleId || !selectedEmployeeId) return;
    await assignMutation.mutateAsync({
      ...(form as AssignMetricRequest),
      cycleId: selectedCycleId,
      employeeId: selectedEmployeeId,
    });
    setShowForm(false);
    setForm({ name: '', description: '', weight: 10, objective: '', keyResults: [] });
  };

  const addKeyResult = () => {
    if (keyResultInput.trim()) {
      setForm(f => ({ ...f, keyResults: [...(f.keyResults ?? []), keyResultInput.trim()] }));
      setKeyResultInput('');
    }
  };

  return (
    <div className="p-8">
      <h1 className="mb-6 text-2xl font-bold text-gray-900">Employee Metrics</h1>

      <div className="mb-6 flex gap-4 flex-wrap">
        <div>
          <label htmlFor="select-cycle" className="block text-sm font-medium text-gray-700">Cycle</label>
          <select
            id="select-cycle"
            value={selectedCycleId}
            onChange={e => setSelectedCycleId(e.target.value)}
            className="mt-1 rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          >
            <option value="">Select cycle</option>
            {cycles.map(c => (
              <option key={c.id} value={c.id}>{c.name} ({c.type})</option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="select-employee" className="block text-sm font-medium text-gray-700">Employee ID</label>
          <input
            id="select-employee"
            type="text"
            placeholder="Enter employee UUID"
            value={selectedEmployeeId}
            onChange={e => setSelectedEmployeeId(e.target.value)}
            className="mt-1 rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
        </div>
        {selectedCycleId && selectedEmployeeId && (
          <div className="flex items-end">
            <button
              onClick={() => setShowForm(!showForm)}
              className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
            >
              Assign Metric
            </button>
          </div>
        )}
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} className="mb-6 rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-lg font-semibold">Assign Metric</h2>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label htmlFor="metric-name" className="block text-sm font-medium text-gray-700">Name</label>
              <input
                id="metric-name"
                type="text"
                required
                value={form.name}
                onChange={e => setForm(f => ({ ...f, name: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div>
              <label htmlFor="metric-weight" className="block text-sm font-medium text-gray-700">Weight (%)</label>
              <input
                id="metric-weight"
                type="number"
                required
                min={1}
                max={100}
                value={form.weight}
                onChange={e => setForm(f => ({ ...f, weight: Number(e.target.value) }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div className="sm:col-span-2">
              <label htmlFor="metric-description" className="block text-sm font-medium text-gray-700">Description</label>
              <input
                id="metric-description"
                type="text"
                value={form.description}
                onChange={e => setForm(f => ({ ...f, description: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div className="sm:col-span-2">
              <label htmlFor="metric-objective" className="block text-sm font-medium text-gray-700">Objective</label>
              <input
                id="metric-objective"
                type="text"
                value={form.objective}
                onChange={e => setForm(f => ({ ...f, objective: e.target.value }))}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
              />
            </div>
            <div className="sm:col-span-2">
              <label className="block text-sm font-medium text-gray-700">Key Results</label>
              <div className="mt-1 flex gap-2">
                <input
                  type="text"
                  aria-label="New key result"
                  value={keyResultInput}
                  onChange={e => setKeyResultInput(e.target.value)}
                  placeholder="Add key result"
                  className="block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
                />
                <button
                  type="button"
                  onClick={addKeyResult}
                  className="rounded-md border border-gray-300 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50"
                >
                  Add
                </button>
              </div>
              <ul className="mt-2 space-y-1">
                {(form.keyResults ?? []).map((kr, i) => (
                  <li key={i} className="flex items-center gap-2 text-sm text-gray-700">
                    <span>• {kr}</span>
                    <button
                      type="button"
                      aria-label={`Remove key result ${i + 1}`}
                      onClick={() => setForm(f => ({ ...f, keyResults: f.keyResults?.filter((_, j) => j !== i) }))}
                      className="text-red-500 hover:text-red-700"
                    >
                      ×
                    </button>
                  </li>
                ))}
              </ul>
            </div>
          </div>
          <div className="mt-4 flex gap-3">
            <button
              type="submit"
              disabled={assignMutation.isPending}
              className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
            >
              {assignMutation.isPending ? 'Assigning...' : 'Assign'}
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

      {isLoading && <div className="py-4 text-sm text-gray-500">Loading metrics...</div>}

      {!isLoading && selectedCycleId && selectedEmployeeId && (
        <div className="overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                {['Name', 'Weight', 'Objective', 'Key Results', 'Actions'].map(h => (
                  <th key={h} className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200 bg-white">
              {metrics.map(m => (
                <tr key={m.id}>
                  <td className="px-6 py-4 text-sm font-medium text-gray-900">{m.name}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">{m.weight}%</td>
                  <td className="px-6 py-4 text-sm text-gray-500">{m.objective ?? '—'}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">{m.keyResults.length} KRs</td>
                  <td className="px-6 py-4 text-sm">
                    <button
                      onClick={() => deleteMutation.mutate(m.id)}
                      disabled={deleteMutation.isPending}
                      className="text-red-600 hover:text-red-900 disabled:opacity-50"
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {metrics.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-sm text-gray-500">No metrics found for this employee in the selected cycle.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
