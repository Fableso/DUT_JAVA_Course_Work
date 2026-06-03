

import { useState, useEffect } from 'react';

export function useLockoutCountdown(lockedUntil?: string): number {
  const [remaining, setRemaining] = useState<number>(() =>
    lockedUntil ? getRemainingSeconds(lockedUntil) : 0
  );

  useEffect(() => {
    if (!lockedUntil) {
      setRemaining(0);
      return;
    }

    setRemaining(getRemainingSeconds(lockedUntil));
    const interval = setInterval(() => {
      const secs = getRemainingSeconds(lockedUntil);
      setRemaining(secs);
      if (secs <= 0) clearInterval(interval);
    }, 1000);

    return () => clearInterval(interval);
  }, [lockedUntil]);

  return remaining;
}

function getRemainingSeconds(lockedUntil: string): number {
  const diff = Math.floor((new Date(lockedUntil).getTime() - Date.now()) / 1000);
  return Math.max(0, diff);
}

export function formatCountdown(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${m}:${String(s).padStart(2, '0')}`;
}
