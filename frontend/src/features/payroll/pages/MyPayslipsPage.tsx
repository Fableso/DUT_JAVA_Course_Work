
import React, { useState } from 'react';
import { useMyPayslips, useDownloadPayslipPdf } from '../hooks/usePayslip';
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

interface PayslipDetailProps {
  payslip: PayslipResponse;
  onClose: () => void;
  onDownloadPdf: (recordId: string) => void;
  isDownloading: boolean;
}

function PayslipDetail({ payslip, onClose, onDownloadPdf, isDownloading }: PayslipDetailProps) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
      <div className="w-full max-w-lg rounded-xl bg-white shadow-xl">
        <div className="flex items-center justify-between border-b px-6 py-4">
          <h2 className="text-lg font-semibold text-gray-900">
            {MONTH_NAMES[payslip.month]} {payslip.year}
          </h2>
          <button
            onClick={onClose}
            aria-label="Закрити"
            className="text-gray-400 hover:text-gray-600"
          >
            ✕
          </button>
        </div>

        <div className="space-y-3 px-6 py-4">
          <div className="flex justify-between text-sm">
            <span className="text-gray-500">Статус</span>
            <StatusBadge status={payslip.calculationStatus} />
          </div>
          <div className="flex justify-between text-sm">
            <span className="text-gray-500">Співробітник</span>
            <span className="font-medium text-gray-900">{payslip.fullName}</span>
          </div>
          <div className="flex justify-between text-sm">
            <span className="text-gray-500">Таб. номер</span>
            <span className="text-gray-900">{payslip.employeeNumber}</span>
          </div>
          {payslip.departmentName && (
            <div className="flex justify-between text-sm">
              <span className="text-gray-500">Відділ</span>
              <span className="text-gray-900">{payslip.departmentName}</span>
            </div>
          )}
          {(payslip.vacationDays > 0 || payslip.sickDays > 0) && (
            <div className="flex justify-between text-sm">
              <span className="text-gray-500">Відпустка / Лікарняний</span>
              <span className="text-gray-900">
                {payslip.vacationDays} / {payslip.sickDays} дн.
              </span>
            </div>
          )}

          <div className="mt-2 border-t pt-3">
            <div className="space-y-2">
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">Нараховано (оклад)</span>
                <span className="text-gray-900">{fmt(payslip.grossAmount)} грн</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">ПДФО (18%)</span>
                <span className="text-red-600">−{fmt(payslip.incomeTax)} грн</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">ВЗ (5%)</span>
                <span className="text-red-600">−{fmt(payslip.militaryLevy)} грн</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-500">ЄСВ (роботодавець)</span>
                <span className="text-gray-900">{fmt(payslip.esvEmployer)} грн</span>
              </div>
              <div className="flex justify-between border-t pt-2 text-base font-semibold">
                <span className="text-gray-900">До виплати</span>
                <span className="text-green-700">{fmt(payslip.netAmount)} грн</span>
              </div>
            </div>
          </div>
        </div>

        <div className="flex items-center justify-end gap-3 border-t px-6 py-4">
          <button
            onClick={onClose}
            className="rounded-lg border border-gray-300 px-4 py-2 text-sm text-gray-700 hover:bg-gray-50"
          >
            Закрити
          </button>
          {payslip.calculationStatus === 'CONFIRMED' && (
            <button
              onClick={() => onDownloadPdf(payslip.recordId)}
              disabled={isDownloading}
              aria-label={`Завантажити PDF за ${MONTH_NAMES[payslip.month]} ${payslip.year}`}
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {isDownloading ? 'Завантаження…' : '⬇ PDF'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

export const MyPayslipsPage: React.FC = () => {
  const { data: payslips, isLoading, isError } = useMyPayslips();
  const { mutate: downloadPdf, isPending: isDownloading } = useDownloadPayslipPdf();
  const [selected, setSelected] = useState<PayslipResponse | null>(null);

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
    <div className="mx-auto max-w-3xl px-4 py-8">
      <h1 className="mb-6 text-2xl font-bold text-gray-900">Мої розрахункові листки</h1>

      {items.length === 0 ? (
        <div className="rounded-xl border border-dashed border-gray-300 py-16 text-center text-gray-500">
          Розрахункових листків ще немає
        </div>
      ) : (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs font-semibold uppercase tracking-wider text-gray-500">
              <tr>
                <th className="px-4 py-3 text-left">Місяць</th>
                <th className="px-4 py-3 text-left">Рік</th>
                <th className="px-4 py-3 text-left">Статус</th>
                <th className="px-4 py-3 text-right">До виплати</th>
                <th className="px-4 py-3 text-center">Дії</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {items.map((p) => (
                <tr key={p.recordId} className="hover:bg-gray-50">
                  <td className="px-4 py-3 font-medium text-gray-900">{MONTH_NAMES[p.month]}</td>
                  <td className="px-4 py-3 text-gray-700">{p.year}</td>
                  <td className="px-4 py-3">
                    <StatusBadge status={p.calculationStatus} />
                  </td>
                  <td className="px-4 py-3 text-right font-semibold text-green-700">
                    {fmt(p.netAmount)} грн
                  </td>
                  <td className="px-4 py-3 text-center">
                    <button
                      onClick={() => setSelected(p)}
                      aria-label={`Переглянути листок за ${MONTH_NAMES[p.month]} ${p.year}`}
                      className="mr-2 rounded px-2 py-1 text-xs text-blue-600 hover:underline"
                    >
                      Деталі
                    </button>
                    {p.calculationStatus === 'CONFIRMED' && (
                      <button
                        onClick={() => downloadPdf(p.recordId)}
                        disabled={isDownloading}
                        aria-label={`PDF за ${MONTH_NAMES[p.month]} ${p.year}`}
                        className="rounded px-2 py-1 text-xs text-gray-600 hover:underline disabled:opacity-50"
                      >
                        PDF
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selected && (
        <PayslipDetail
          payslip={selected}
          onClose={() => setSelected(null)}
          onDownloadPdf={(id) => downloadPdf(id)}
          isDownloading={isDownloading}
        />
      )}
    </div>
  );
};
