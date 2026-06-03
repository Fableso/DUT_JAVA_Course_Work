

import React from 'react';
import clsx from 'clsx';

interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary';
  isLoading?: boolean;
  children: React.ReactNode;
}

export const Button: React.FC<ButtonProps> = ({
  variant = 'primary',
  isLoading = false,
  children,
  className,
  disabled,
  ...props
}) => {
  const isDisabled = disabled || isLoading;

  return (
    <button
      disabled={isDisabled}
      aria-disabled={isDisabled}
      className={clsx(
        'w-full rounded-lg px-4 py-2.5 text-sm font-semibold transition-all duration-150',
        'focus:outline-none focus:ring-2 focus:ring-offset-2',
        variant === 'primary' && [
          'bg-primary-600 text-white',
          'hover:bg-primary-700 focus:ring-primary-500',
          isDisabled && 'cursor-not-allowed bg-gray-400 hover:bg-gray-400',
        ],
        variant === 'secondary' && [
          'border border-gray-300 bg-white text-gray-700',
          'hover:bg-gray-50 focus:ring-gray-300',
          isDisabled && 'cursor-not-allowed opacity-50',
        ],
        className
      )}
      {...props}
    >
      {isLoading ? (
        <span className="flex items-center justify-center gap-2">
          <svg
            className="h-4 w-4 animate-spin"
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
            aria-hidden="true"
          >
            <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
            <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z" />
          </svg>
          Завантаження...
        </span>
      ) : (
        children
      )}
    </button>
  );
};
