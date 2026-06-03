
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import {
  useCalculationRecords,
  useCalculations,
  useConfirmPayment,
  useDownloadPdf,
  useRunCalculation,
} from '../hooks/usePayrollCalculation';
import type {
  CalculationSummaryResponse,
  PayrollRecordResponse,
} from '../types/payrollCalculation.types';
import { useAppSelector } from '@/shared/hooks/useAppStore';
import { useQuery } from '@tanstack/react-query';
import { fetchDepartments } from '@/features/employee/api/departmentsApi';

const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

const runSchema = z.object({
  year: z.coerce.number().min(1900).max(2200),
  month: z.coerce.number().min(1).max(12),
});

type RunFormValues = z.infer<typeof runSchema>;

interface RecordsTableProps {
  calculationId: string;
  skippedCount: number;
  isConfirmed: boolean;
  canConfirm: boolean;
  onConfirm: () => void;
  isConfirming: boolean;
  onDownloadPdf: () => void;
  isDownloading: boolean;
}

const RecordsTable: React.FC<RecordsTableProps> = ({
  calculationId,
  skippedCount,
  isConfirmed,
  canConfirm,
  onConfirm,
  isConfirming,
  onDownloadPdf,
  isDownloading,
}) => {
  const navigate = useNavigate();
  const [departmentId, setDepartmentId] = useState<string>('');
  const { data: departments } = useQuery({ queryKey: ['departments'], queryFn: fetchDepartments });
  const { data: records, isLoading } = useCalculationRecords(
    calculationId,
    departmentId || undefined,
  );

  if (isLoading) return <p className="text-gray-500 mt-4">Loading records...</p>;

  if (!records || records.length === 0) {
    return (
      <div>
        {renderFiltersAndActions()}
        <p className="text-gray-500 mt-4">No records found.</p>
      </div>
    );
  }

  type Totals = Omit<PayrollRecordResponse, 'id' | 'employeeId' | 'employeeNumber' | 'fullName' | 'departmentId' | 'departmentName' | 'vacationDays' | 'sickDays'>;
  const totals = records.reduce<Totals>(
    (acc, r) => ({
      grossAmount:  acc.grossAmount  + r.grossAmount,
      incomeTax:    acc.incomeTax    + r.incomeTax,
      militaryLevy: acc.militaryLevy + r.militaryLevy,
      esvEmployer:  acc.esvEmployer  + r.esvEmployer,
      netAmount:    acc.netAmount    + r.netAmount,
    }),
    { grossAmount: 0, incomeTax: 0, militaryLevy: 0, esvEmployer: 0, netAmount: 0 },
  );

  function renderFiltersAndActions() {
    return (
      <div className="flex flex-wrap gap-3 items-center mb-4">
        {/* AC2: department filter */}
        <div>
          <label htmlFor="dept-filter" className="sr-only">Filter by department</label>
          <select
            id="dept-filter"
            value={departmentId}
            onChange={(e) => setDepartmentId(e.target.value)}
            className="border border-gray-300 rounded px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            aria-label="Filter by department"
          >
            <option value="">All departments</option>
            {departments?.map((d) => (
              <option key={d.id} value={d.id}>{d.name}</option>
            ))}
          </select>
        </div>

        {/* AC4: Confirm payment (ACCOUNTANT/ADMIN only, DRAFT only) */}
        {canConfirm && !isConfirmed && (
          <button
            onClick={onConfirm}
            disabled={isConfirming}
            className="bg-green-600 hover:bg-green-700 disabled:opacity-50 text-white px-4 py-1.5 rounded text-sm font-medium"
            aria-label="Confirm payment"
          >
            {isConfirming ? 'Confirming...' : '✓ Confirm Payment'}
          </button>
        )}

        {/* AC5: Download PDF (confirmed only) */}
        {isConfirmed && (
          <button
            onClick={onDownloadPdf}
            disabled={isDownloading}
            className="bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white px-4 py-1.5 rounded text-sm font-medium"
            aria-label="Download PDF"
          >
            {isDownloading ? 'Generating...' : '⬇ Download PDF'}
          </button>
        )}
      </div>
    );
  }

  return (
    <div className="mt-2">
      {skippedCount > 0 && (
        <div
          role="alert"
          className="mb-3 rounded bg-yellow-50 border border-yellow-300 px-4 py-2 text-yellow-800 text-sm"
        >
          {skippedCount} employee(s) skipped — no salary record for this period.
        </div>
      )}

      {renderFiltersAndActions()}

      <div className="overflow-x-auto">
        <table className="min-w-full text-sm border border-gray-200 rounded">
          <thead className="bg-gray-100 text-xs uppercase text-gray-600">
            <tr>
              <th className="px-3 py-2 text-left">Employee #</th>
              <th className="px-3 py-2 text-left">Full Name</th>
              <th className="px-3 py-2 text-left">Department</th>
              <th className="px-3 py-2 text-right">Vacation (d)</th>
              <th className="px-3 py-2 text-right">Sick (d)</th>
              <th className="px-3 py-2 text-right">Gross</th>
              <th className="px-3 py-2 text-right">Tax 18%</th>
              <th className="px-3 py-2 text-right">Mil. 5%</th>
              <th className="px-3 py-2 text-right">ESV 22%</th>
              <th className="px-3 py-2 text-right">Net</th>
              <th className="px-3 py-2 text-center">Payslips</th>
            </tr>
          </thead>
          <tbody>
            {records.map((r) => (
              <tr key={r.id} className="border-t border-gray-100 hover:bg-gray-50">
                <td className="px-3 py-2 text-gray-500">{r.employeeNumber}</td>
                <td className="px-3 py-2 font-medium">{r.fullName}</td>
                <td className="px-3 py-2 text-gray-600">{r.departmentName ?? '—'}</td>
                <td className="px-3 py-2 text-right">{r.vacationDays}</td>
                <td className="px-3 py-2 text-right">{r.sickDays}</td>
                <td className="px-3 py-2 text-right">{r.grossAmount.toLocaleString()}</td>
                <td className="px-3 py-2 text-right text-red-600">{r.incomeTax.toLocaleString()}</td>
                <td className="px-3 py-2 text-right text-orange-600">{r.militaryLevy.toLocaleString()}</td>
                <td className="px-3 py-2 text-right text-blue-600">{r.esvEmployer.toLocaleString()}</td>
                <td className="px-3 py-2 text-right font-semibold text-green-700">{r.netAmount.toLocaleString()}</td>
                <td className="px-3 py-2 text-center">
                  <button
                    onClick={() => navigate(`/payroll/employees/${r.employeeId}/payslips`)}
                    aria-label={`View payslips for ${r.fullName}`}
                    className="rounded px-2 py-1 text-xs text-blue-600 hover:underline"
                  >
                    Листки
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
          {/* AC3: totals row */}
          <tfoot className="bg-gray-50 font-semibold border-t-2 border-gray-300">
            <tr>
              <td colSpan={5} className="px-3 py-2">Total</td>
              <td className="px-3 py-2 text-right">{totals.grossAmount.toLocaleString()}</td>
              <td className="px-3 py-2 text-right text-red-600">{totals.incomeTax.toLocaleString()}</td>
              <td className="px-3 py-2 text-right text-orange-600">{totals.militaryLevy.toLocaleString()}</td>
              <td className="px-3 py-2 text-right text-blue-600">{totals.esvEmployer.toLocaleString()}</td>
              <td className="px-3 py-2 text-right text-green-700">{totals.netAmount.toLocaleString()}</td>
              <td />
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  );
};

const PayrollCalculationPage: React.FC = () => {
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [toast, setToast] = useState<{ msg: string; type: 'success' | 'error' } | null>(null);

  const user = useAppSelector((s) => s.auth.user);
  const isAccountant = user?.role === 'ACCOUNTANT' || user?.role === 'ADMIN';
  const isHrManager   = user?.role === 'HR_MANAGER';

  const { data: calculations, isLoading } = useCalculations();
  const runMutation     = useRunCalculation();
  const confirmMutation = useConfirmPayment();
  const pdfMutation     = useDownloadPdf();

  const currentYear = new Date().getFullYear();
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<RunFormValues>({
    resolver: zodResolver(runSchema),
    defaultValues: { year: currentYear, month: new Date().getMonth() + 1 },
  });

  const onSubmit = async (values: RunFormValues) => {
    try {
      const result = await runMutation.mutateAsync(values);
      setToast({ msg: `Calculation complete: ${result.employeeCount} employees processed.`, type: 'success' });
      setSelectedId(result.id);
    } catch (err: unknown) {
      setToast({ msg: err instanceof Error ? err.message : 'Failed to run calculation', type: 'error' });
    }
  };

  const handleConfirm = async () => {
    if (!selectedId) return;
    try {
      await confirmMutation.mutateAsync(selectedId);
      setToast({ msg: 'Payment confirmed successfully.', type: 'success' });
    } catch (err: unknown) {
      setToast({ msg: err instanceof Error ? err.message : 'Failed to confirm payment', type: 'error' });
    }
  };

  const handleDownloadPdf = async () => {
    if (!selectedCalc) return;
    try {
      await pdfMutation.mutateAsync({
        id: selectedCalc.id,
        filename: `payroll-${selectedCalc.year}-${String(selectedCalc.month).padStart(2, '0')}.pdf`,
      });
    } catch (err: unknown) {
      setToast({ msg: err instanceof Error ? err.message : 'Failed to download PDF', type: 'error' });
    }
  };

  const selectedCalc: CalculationSummaryResponse | undefined =
    calculations?.find((c) => c.id === selectedId);

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <h1 className="text-2xl font-bold text-gray-800 mb-6">Payroll Statement</h1>

      {toast && (
        <div
          role="alert"
          className={`mb-4 rounded px-4 py-3 text-sm ${
            toast.type === 'success'
              ? 'bg-green-50 border border-green-300 text-green-800'
              : 'bg-red-50 border border-red-300 text-red-800'
          }`}
        >
          {toast.msg}
          <button
            onClick={() => setToast(null)}
            className="ml-3 font-semibold"
            aria-label="Dismiss notification"
          >
            ×
          </button>
        </div>
      )}

      {/* Run Calculation — ACCOUNTANT/ADMIN only (AC6: hidden from HR_MANAGER) */}
      {!isHrManager && (
        <section className="bg-white rounded-lg border border-gray-200 p-5 mb-6">
          <h2 className="text-lg font-semibold mb-4">Run Calculation</h2>
          <form onSubmit={handleSubmit(onSubmit)} noValidate className="flex flex-wrap gap-4 items-end">
            <div>
              <label htmlFor="month" className="block text-sm font-medium text-gray-700 mb-1">Month</label>
              <select
                id="month"
                {...register('month')}
                className="border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                aria-describedby={errors.month ? 'month-error' : undefined}
              >
                {MONTH_NAMES.map((name, i) => (
                  <option key={name} value={i + 1}>{name}</option>
                ))}
              </select>
              {errors.month && (
                <span id="month-error" role="alert" className="text-red-600 text-xs mt-1 block">
                  {errors.month.message}
                </span>
              )}
            </div>

            <div>
              <label htmlFor="year" className="block text-sm font-medium text-gray-700 mb-1">Year</label>
              <input
                id="year"
                type="number"
                {...register('year')}
                className="border border-gray-300 rounded px-3 py-2 text-sm w-28 focus:outline-none focus:ring-2 focus:ring-blue-500"
                aria-describedby={errors.year ? 'year-error' : undefined}
              />
              {errors.year && (
                <span id="year-error" role="alert" className="text-red-600 text-xs mt-1 block">
                  {errors.year.message}
                </span>
              )}
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white px-5 py-2 rounded text-sm font-medium"
            >
              {isSubmitting ? 'Running...' : 'Run Calculation'}
            </button>
          </form>
        </section>
      )}

      {/* Calculation History */}
      <section className="bg-white rounded-lg border border-gray-200 p-5 mb-6">
        <h2 className="text-lg font-semibold mb-4">
          {isHrManager ? 'Confirmed Statements' : 'Calculation History'}
        </h2>
        {isLoading ? (
          <p className="text-gray-500 text-sm">Loading...</p>
        ) : !calculations || calculations.length === 0 ? (
          <p className="text-gray-500 text-sm">No calculations yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full text-sm border border-gray-200 rounded">
              <thead className="bg-gray-100 text-xs uppercase text-gray-600">
                <tr>
                  <th className="px-3 py-2 text-left">Period</th>
                  <th className="px-3 py-2 text-left">Status</th>
                  <th className="px-3 py-2 text-right">Employees</th>
                  <th className="px-3 py-2 text-right">Total Gross</th>
                  <th className="px-3 py-2 text-right">Total Net</th>
                  <th className="px-3 py-2" />
                </tr>
              </thead>
              <tbody>
                {calculations.map((c) => (
                  <tr
                    key={c.id}
                    className={`border-t border-gray-100 cursor-pointer hover:bg-blue-50 ${selectedId === c.id ? 'bg-blue-50' : ''}`}
                    onClick={() => setSelectedId(c.id)}
                  >
                    <td className="px-3 py-2 font-medium">{MONTH_NAMES[c.month - 1]} {c.year}</td>
                    <td className="px-3 py-2">
                      <span
                        className={`text-xs px-2 py-1 rounded-full font-semibold ${
                          c.status === 'CONFIRMED'
                            ? 'bg-green-100 text-green-800'
                            : 'bg-yellow-100 text-yellow-800'
                        }`}
                      >
                        {c.status === 'CONFIRMED' ? 'Confirmed' : 'Draft'}
                      </span>
                    </td>
                    <td className="px-3 py-2 text-right">{c.employeeCount}</td>
                    <td className="px-3 py-2 text-right">{c.totalGross.toLocaleString()}</td>
                    <td className="px-3 py-2 text-right font-semibold text-green-700">
                      {c.totalNet.toLocaleString()}
                    </td>
                    <td className="px-3 py-2 text-right">
                      <button
                        onClick={(e) => { e.stopPropagation(); setSelectedId(c.id); }}
                        className="text-blue-600 hover:underline text-xs"
                        aria-label={`View records for ${MONTH_NAMES[c.month - 1]} ${c.year}`}
                      >
                        View
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* Selected statement detail */}
      {selectedCalc && (
        <section className="bg-white rounded-lg border border-gray-200 p-5">
          <div className="flex items-center justify-between mb-1">
            <h2 className="text-lg font-semibold">
              Statement — {MONTH_NAMES[selectedCalc.month - 1]} {selectedCalc.year}
            </h2>
            <span
              className={`text-xs px-2 py-1 rounded-full font-semibold ${
                selectedCalc.status === 'CONFIRMED'
                  ? 'bg-green-100 text-green-800'
                  : 'bg-yellow-100 text-yellow-800'
              }`}
            >
              {selectedCalc.status === 'CONFIRMED' ? 'Confirmed' : 'Draft'}
            </span>
          </div>
          <p className="text-sm text-gray-500 mb-4">
            {selectedCalc.employeeCount} employees · {selectedCalc.skippedCount} skipped
          </p>
          <RecordsTable
            calculationId={selectedCalc.id}
            skippedCount={selectedCalc.skippedCount}
            isConfirmed={selectedCalc.status === 'CONFIRMED'}
            canConfirm={isAccountant}
            onConfirm={handleConfirm}
            isConfirming={confirmMutation.isPending}
            onDownloadPdf={handleDownloadPdf}
            isDownloading={pdfMutation.isPending}
          />
        </section>
      )}
    </div>
  );
};

export default PayrollCalculationPage;
