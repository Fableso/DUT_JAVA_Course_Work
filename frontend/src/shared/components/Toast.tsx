

import React, { useEffect } from 'react';
import clsx from 'clsx';

export type ToastType = 'error' | 'warning' | 'info' | 'success';

export interface ToastProps {
  id: string;
  type: ToastType;
  message: string;
  onClose: (id: string) => void;

  duration?: number;
}

export const Toast: React.FC<ToastProps> = ({
  id,
  type,
  message,
  onClose,
  duration = 5000,
}) => {
  useEffect(() => {
    if (duration === 0) return;
    const timer = setTimeout(() => onClose(id), duration);
    return () => clearTimeout(timer);
  }, [id, duration, onClose]);

  const styles: Record<ToastType, string> = {
    error:   'bg-red-50 border-red-400 text-red-800',
    warning: 'bg-amber-50 border-amber-400 text-amber-800',
    info:    'bg-blue-50 border-blue-400 text-blue-800',
    success: 'bg-green-50 border-green-400 text-green-800',
  };

  const icons: Record<ToastType, string> = {
    error:   '⚠',
    warning: '🔒',
    info:    'ℹ',
    success: '✓',
  };

  return (
    <div
      role="alert"
      aria-live="assertive"
      className={clsx(
        'flex items-start gap-3 rounded-lg border px-4 py-3 shadow-md',
        'w-full max-w-sm text-sm',
        styles[type]
      )}
    >
      <span aria-hidden="true" className="text-base">{icons[type]}</span>
      <span className="flex-1">{message}</span>
      <button
        onClick={() => onClose(id)}
        aria-label="Закрити повідомлення"
        className="ml-2 shrink-0 opacity-60 hover:opacity-100"
      >
        ✕
      </button>
    </div>
  );
};

export interface ToastItem {
  id: string;
  type: ToastType;
  message: string;
  duration?: number;
}

interface ToastContainerProps {
  toasts: ToastItem[];
  onClose: (id: string) => void;
}

export const ToastContainer: React.FC<ToastContainerProps> = ({ toasts, onClose }) => (
  <div
    aria-label="Повідомлення"
    className="fixed right-4 top-4 z-50 flex flex-col gap-2"
  >
    {toasts.map((t) => (
      <Toast key={t.id} {...t} onClose={onClose} />
    ))}
  </div>
);
