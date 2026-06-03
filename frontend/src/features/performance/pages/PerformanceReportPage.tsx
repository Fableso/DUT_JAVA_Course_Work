import React, { useState } from 'react';
import { useCycles, usePerformanceReport } from '../hooks/usePerformance';

export const PerformanceReportPage: React.FC = () => {
  const { data: cycles = [] } = useCycles();
  const [selectedCycleId, setSelectedCycleId] = useState('');
  const [departmentId, setDepartmentId] = useState('');

  const { data: report, isLoading } = usePerformanceReport(selectedCycleId, departmentId || undefined, !!selectedCycleId);

  return (
    <div className="p-8">
      <h1 className="mb-6 text-2xl font-bold text-gray-900">Performance Report</h1>

      <div className="mb-6 flex gap-4 flex-wrap">
        <div>
          <label htmlFor="report-cycle" className="block text-sm font-medium text-gray-700">Cycle</label>
          <select
            id="report-cycle"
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
          <label htmlFor="report-dept" className="block text-sm font-medium text-gray-700">Department ID (optional)</label>
          <input
            id="report-dept"
            type="text"
            placeholder="Filter by department UUID"
            value={departmentId}
            onChange={e => setDepartmentId(e.target.value)}
            className="mt-1 rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
          />
        </div>
      </div>

      {selectedCycleId && report && (
        <div className="mb-4 flex gap-6">
          <div className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm">
            <p className="text-xs text-gray-500">Company Average</p>
            <p className="text-2xl font-bold text-indigo-600">
              {report.companyAverage != null ? `${report.companyAverage.toFixed(1)}%` : '—'}
            </p>
          </div>
          {departmentId && (
            <div className="rounded-lg border border-gray-200 bg-white p-4 shadow-sm">
              <p className="text-xs text-gray-500">Department Average</p>
              <p className="text-2xl font-bold text-indigo-600">
                {report.departmentAverage != null ? `${report.departmentAverage.toFixed(1)}%` : '—'}
              </p>
            </div>
          )}
        </div>
      )}

      {isLoading && <div className="py-4 text-sm text-gray-500">Loading report...</div>}

      {!isLoading && selectedCycleId && report && (
        <div className="overflow-hidden rounded-lg border border-gray-200 bg-white shadow-sm">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                {['Employee', 'Department', 'Position', 'Score', 'Rating Status'].map(h => (
                  <th key={h} className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-200 bg-white">
              {report.entries.map(e => (
                <tr key={e.employeeId}>
                  <td className="px-6 py-4 text-sm font-medium text-gray-900">{e.fullName}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">{e.departmentName}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">{e.positionName}</td>
                  <td className="px-6 py-4 text-sm text-gray-500">
                    {e.weightedScore != null ? `${e.weightedScore.toFixed(1)}%` : '—'}
                  </td>
                  <td className="px-6 py-4">
                    <span className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                      e.ratingStatus === 'FINALIZED' ? 'bg-green-100 text-green-800' :
                      e.ratingStatus === 'DRAFT' ? 'bg-yellow-100 text-yellow-800' :
                      'bg-gray-100 text-gray-800'
                    }`}>
                      {e.ratingStatus}
                    </span>
                  </td>
                </tr>
              ))}
              {report.entries.length === 0 && (
                <tr>
                  <td colSpan={5} className="px-6 py-8 text-center text-sm text-gray-500">No data for selected cycle.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}

      {!selectedCycleId && (
        <div className="rounded-lg border border-dashed border-gray-300 p-12 text-center">
          <p className="text-sm text-gray-500">Select an evaluation cycle to view the report.</p>
        </div>
      )}
    </div>
  );
};
