
import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useEmployeePayslips, useDownloadPayslipPdf } from '../hooks/usePayslip';
import type { PayslipResponse } from '../types/payslip.types';

const MONTH_NAMES = [
  '', 'Січень', 'Лютий', 'Березень', 'Квітень', 'Травень', 'Червень',
  'Липень', 'Серпень', 'Вересень', 'Жовтень', 'Листопад', 'Грудень',
];

function fmt(value: number): string {
  return value.toLocaleString('uk-UA', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function StatusBadge({ status }: { status: PayslipResponse['calculationStatus'] }) {
  return status === 'CONFIRMED' ? (
    <span className="inline-flex items-center rounded-full bg-green-100 px-2.5 py-0.5 text-xs font-medium text-green-800">
      Виплачено
    </span>
  ) : (
    <span className="inline-flex items-center rounded-full bg-yellow-100 px-2.5 py-0.5 text-xs font-medium text-yellow-800">
      Чернетка
    </span>
  );
}

export const EmployeePayslipsPage: React.FC = () => {
  const { employeeId } = useParams<{ employeeId: string }>();
  const navigate = useNavigate();
  const { data: payslips, isLoading, isError } = useEmployeePayslips(employeeId);
  const { mutate: downloadPdf, isPending: isDownloading } = useDownloadPayslipPdf();

  const employeeName = payslips && payslips.length > 0 ? payslips[0].fullName : 'Співробітник';

  if (isLoading) {
    return (
      <div className="flex min-h-[200px] items-center justify-center">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-blue-500 border-t-transparent" />
      </div>
    );
  }

  if (isError) {
    return (
      <div className="rounded-lg bg-red-50 p-4 text-sm text-red-700" role="alert">
        Помилка завантаження розрахункових листків.
      </div>
    );
  }

  const items = payslips ?? [];

  return (
    <div className="mx-auto max-w-4xl px-4 py-8">
      <div className="mb-6 flex items-center gap-4">
        <button
          onClick={() => navigate(-1)}
          aria-label="Назад"
          className="rounded-lg border border-gray-300 px-3 py-1.5 text-sm text-gray-600 hover:bg-gray-50"
        >
          ← Назад
        </button>
        <h1 className="text-2xl font-bold text-gray-900">
          Розрахункові листки — {employeeName}
        </h1>
      </div>

      {items.length === 0 ? (
        <div className="rounded-xl border border-dashed border-gray-300 py-16 text-center text-gray-500">
          Розрахункових листків ще немає
        </div>
      ) : (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs font-semibold uppercase tracking-wider text-gray-500">
              <tr>
                <th className="px-4 py-3 text-left">Місяць / Рік</th>
                <th className="px-4 py-3 text-left">Відділ</th>
                <th className="px-4 py-3 text-left">Статус</th>
                <th className="px-4 py-3 text-right">Нараховано</th>
                <th className="px-4 py-3 text-right">ПДФО</th>
                <th className="px-4 py-3 text-right">ВЗ</th>
                <th className="px-4 py-3 text-right">До виплати</th>
                <th className="px-4 py-3 text-center">PDF</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {items.map((p) => (
                <tr key={p.recordId} className="hover:bg-gray-50">
                  <td className="px-4 py-3 font-medium text-gray-900">
                    {MONTH_NAMES[p.month]} {p.year}
                  </td>
                  <td className="px-4 py-3 text-gray-600">{p.departmentName ?? '—'}</td>
                  <td className="px-4 py-3">
                    <StatusBadge status={p.calculationStatus} />
                  </td>
                  <td className="px-4 py-3 text-right text-gray-700">{fmt(p.grossAmount)}</td>
                  <td className="px-4 py-3 text-right text-red-600">−{fmt(p.incomeTax)}</td>
                  <td className="px-4 py-3 text-right text-red-600">−{fmt(p.militaryLevy)}</td>
                  <td className="px-4 py-3 text-right font-semibold text-green-700">
                    {fmt(p.netAmount)} грн
                  </td>
                  <td className="px-4 py-3 text-center">
                    {p.calculationStatus === 'CONFIRMED' ? (
                      <button
                        onClick={() => downloadPdf(p.recordId)}
                        disabled={isDownloading}
                        aria-label={`PDF за ${MONTH_NAMES[p.month]} ${p.year}`}
                        className="rounded px-2 py-1 text-xs text-blue-600 hover:underline disabled:opacity-50"
                      >
                        ⬇ PDF
                      </button>
                    ) : (
                      <span className="text-xs text-gray-400">—</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};
