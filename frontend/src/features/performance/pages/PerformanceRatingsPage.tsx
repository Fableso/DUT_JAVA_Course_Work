import React, { useState } from 'react';
import { useRatingsForEmployee, useMyRatings, useSaveDraftRating, useFinalizeRating } from '../hooks/usePerformance';

export const PerformanceRatingsPage: React.FC = () => {
  const [employeeId, setEmployeeId] = useState('');
  const [showMyRatings, setShowMyRatings] = useState(false);
  const [ratingForm, setRatingForm] = useState({ metricId: '', score: 3, comment: '' });

  const { data: employeeRatings = [], isLoading: loadingEmp } = useRatingsForEmployee(employeeId, !!employeeId && !showMyRatings);
  const { data: myRatings = [], isLoading: loadingMy } = useMyRatings();
  const saveDraftMutation = useSaveDraftRating();
  const finalizeMutation = useFinalizeRating();

  const handleDraft = async (e: React.FormEvent) => {
    e.preventDefault();
    await saveDraftMutation.mutateAsync({
      metricId: ratingForm.metricId,
      score: ratingForm.score,
      comment: ratingForm.comment,
    });
    setRatingForm({ metricId: '', score: 3, comment: '' });
  };

  const handleFinalize = async (e: React.FormEvent) => {
    e.preventDefault();
    await finalizeMutation.mutateAsync({
      metricId: ratingForm.metricId,
      score: ratingForm.score,
      comment: ratingForm.comment,
    });
    setRatingForm({ metricId: '', score: 3, comment: '' });
  };

  const displayedRatings = showMyRatings ? myRatings : employeeRatings;
  const isLoading = showMyRatings ? loadingMy : loadingEmp;

  return (
    <div className="p-8">
      <h1 className="mb-6 text-2xl font-bold text-gray-900">Performance Ratings</h1>

      <div className="mb-6 flex gap-4 items-end flex-wrap">
        <div className="flex items-center gap-2">
          <button
            onClick={() => setShowMyRatings(false)}
            className={`rounded-md px-4 py-2 text-sm font-medium ${!showMyRatings ? 'bg-indigo-600 text-white' : 'border border-gray-300 text-gray-700 hover:bg-gray-50'}`}
          >
            Employee Ratings
          </button>
          <button
            onClick={() => setShowMyRatings(true)}
            className={`rounded-md px-4 py-2 text-sm font-medium ${showMyRatings ? 'bg-indigo-600 text-white' : 'border border-gray-300 text-gray-700 hover:bg-gray-50'}`}
          >
            My Ratings
          </button>
        </div>
        {!showMyRatings && (
          <div>
            <label htmlFor="emp-id" className="block text-sm font-medium text-gray-700">Employee ID</label>
            <input
              id="emp-id"
              type="text"
              placeholder="Enter employee UUID"
              value={employeeId}
              onChange={e => setEmployeeId(e.target.value)}
              className="mt-1 rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
        )}
      </div>

      <div className="mb-6 rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <h2 className="mb-4 text-lg font-semibold">Rate a Metric</h2>
        <form className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div>
            <label htmlFor="metric-id-input" className="block text-sm font-medium text-gray-700">Metric ID</label>
            <input
              id="metric-id-input"
              type="text"
              value={ratingForm.metricId}
              onChange={e => setRatingForm(f => ({ ...f, metricId: e.target.value }))}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div>
            <label htmlFor="score-input" className="block text-sm font-medium text-gray-700">Score (1–5)</label>
            <input
              id="score-input"
              type="number"
              min={1}
              max={5}
              value={ratingForm.score}
              onChange={e => setRatingForm(f => ({ ...f, score: Number(e.target.value) }))}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div>
            <label htmlFor="comment-input" className="block text-sm font-medium text-gray-700">Comment</label>
            <input
              id="comment-input"
              type="text"
              value={ratingForm.comment}
              onChange={e => setRatingForm(f => ({ ...f, comment: e.target.value }))}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>
          <div className="sm:col-span-3 flex gap-3">
            <button
              type="submit"
              onClick={handleDraft}
              disabled={saveDraftMutation.isPending || !ratingForm.metricId}
              className="rounded-md bg-yellow-500 px-4 py-2 text-sm font-medium text-white hover:bg-yellow-600 disabled:opacity-50"
            >
              {saveDraftMutation.isPending ? 'Saving...' : 'Save Draft'}
            </button>
            <button
              type="button"
              onClick={handleFinalize}
              disabled={finalizeMutation.isPending || !ratingForm.metricId}
              className="rounded-md bg-green-600 px-4 py-2 text-sm font-medium text-white hover:bg-green-700 disabled:opacity-50"
            >
              {finalizeMutation.isPending ? 'Finalizing...' : 'Finalize'}
            </button>
          </div>
        </form>
      </div>

      {isLoading && <div className="py-4 text-sm text-gray-500">Loading ratings...</div>}

      <div className="overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              {['Metric', 'Weight', 'Score', 'Status', 'Comment'].map(h => (
                <th key={h} className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200 bg-white">
            {displayedRatings.map(r => (
              <tr key={r.id}>
                <td className="px-6 py-4 text-sm font-medium text-gray-900">{r.metricName}</td>
                <td className="px-6 py-4 text-sm text-gray-500">{r.weight}%</td>
                <td className="px-6 py-4 text-sm text-gray-500">{r.score ?? '—'}</td>
                <td className="px-6 py-4">
                  <span className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                    r.status === 'FINALIZED' ? 'bg-green-100 text-green-800' : 'bg-yellow-100 text-yellow-800'
                  }`}>
                    {r.status}
                  </span>
                </td>
                <td className="px-6 py-4 text-sm text-gray-500">{r.comment ?? '—'}</td>
              </tr>
            ))}
            {!isLoading && displayedRatings.length === 0 && (
              <tr>
                <td colSpan={5} className="px-6 py-8 text-center text-sm text-gray-500">No ratings found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
