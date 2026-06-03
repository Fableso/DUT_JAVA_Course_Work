import React, { useEffect, useMemo, useState } from 'react';
import { NavLink, Navigate, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAppDispatch, useAppSelector } from '@/shared/hooks/useAppStore';
import { logout } from '@/features/auth/store/authSlice';
import { logoutApi } from '@/features/auth/api/authApi';
import type { Role } from '@/features/auth/types/auth.types';

interface NavigationItem {
  label: string;
  to: string;
  icon: string;
  roles?: Role[];
}

interface NavigationGroup {
  title: string;
  items: NavigationItem[];
}

const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Admin',
  HR_MANAGER: 'HR Manager',
  EMPLOYEE: 'Employee',
  DEPT_MANAGER: 'Department Manager',
  ACCOUNTANT: 'Accountant',
};

const NAVIGATION: NavigationGroup[] = [
  {
    title: 'Overview',
    items: [
      { label: 'Dashboard', to: '/dashboard', icon: '🏠' },
      { label: 'My Profile', to: '/my-profile', icon: '👤' },
    ],
  },
  {
    title: 'My Work',
    items: [
      { label: 'My Payslips', to: '/my-payslips', icon: '📄' },
      { label: 'My Leaves', to: '/my-leaves', icon: '🏖️' },
      { label: 'My Ratings', to: '/performance/ratings', icon: '⭐' },
    ],
  },
  {
    title: 'Employees',
    items: [
      { label: 'Employees', to: '/employees', icon: '👥', roles: ['ADMIN', 'HR_MANAGER'] },
      { label: 'Departments', to: '/departments', icon: '🏢', roles: ['ADMIN', 'HR_MANAGER'] },
      { label: 'Positions', to: '/positions', icon: '💼', roles: ['ADMIN', 'HR_MANAGER'] },
    ],
  },
  {
    title: 'Payroll',
    items: [
      { label: 'Salary Records', to: '/payroll/salary', icon: '💰', roles: ['ADMIN', 'HR_MANAGER', 'ACCOUNTANT'] },
      { label: 'Payroll Runs', to: '/payroll/calculations', icon: '📈', roles: ['ADMIN', 'HR_MANAGER', 'ACCOUNTANT'] },
    ],
  },
  {
    title: 'Leave Management',
    items: [
      { label: 'Leave Approvals', to: '/leave/approvals', icon: '✅', roles: ['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER'] },
      { label: 'Leave Calendar', to: '/leave/calendar', icon: '📅', roles: ['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER'] },
      { label: 'Leave Balances', to: '/leave/balances', icon: '📊', roles: ['ADMIN', 'HR_MANAGER'] },
    ],
  },
  {
    title: 'Performance',
    items: [
      { label: 'Evaluation Cycles', to: '/performance/cycles', icon: '🎯', roles: ['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER'] },
      { label: 'Employee Metrics', to: '/performance/metrics', icon: '📋', roles: ['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER'] },
      { label: 'Performance Report', to: '/performance/report', icon: '📊', roles: ['ADMIN', 'HR_MANAGER', 'DEPT_MANAGER'] },
    ],
  },
  {
    title: 'Administration',
    items: [{ label: 'User Management', to: '/users', icon: '🔧', roles: ['ADMIN'] }],
  },
];

function isVisibleForRole(item: NavigationItem, role: Role): boolean {
  return !item.roles || item.roles.includes(role);
}

function navLinkClassName(isActive: boolean): string {
  return [
    'flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors',
    isActive
      ? 'bg-primary-50 text-primary-700 shadow-sm ring-1 ring-primary-100'
      : 'text-gray-600 hover:bg-gray-100 hover:text-gray-900',
  ].join(' ');
}

export const AppLayout: React.FC = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const dispatch = useAppDispatch();
  const { user } = useAppSelector((state) => state.auth);
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);

  useEffect(() => {
    setIsSidebarOpen(false);
  }, [location.pathname]);

  const navigationGroups = useMemo(() => {
    if (!user) {
      return [];
    }

    return NAVIGATION.map((group) => ({
      ...group,
      items: group.items.filter((item) => isVisibleForRole(item, user.role)),
    })).filter((group) => group.items.length > 0);
  }, [user]);

  const handleLogout = async () => {
    setIsLoggingOut(true);
    try {
      await logoutApi();
    } catch {
      // Ignore API logout errors and always clear local auth state.
    } finally {
      dispatch(logout());
      setIsLoggingOut(false);
      navigate('/login', { replace: true });
    }
  };

  if (!user) {
    return <Outlet />;
  }

  // Force password change — block all navigation except /my-profile
  if (user.mustChangePassword && !location.pathname.startsWith('/my-profile')) {
    return <Navigate to="/my-profile?forceChange=1" replace />;
  }

  return (
    <div className="min-h-screen bg-gray-50 text-gray-900">
      <header className="sticky top-0 z-30 flex items-center justify-between border-b border-gray-200 bg-white px-4 py-3 md:hidden">
        <button
          type="button"
          onClick={() => setIsSidebarOpen((value) => !value)}
          className="inline-flex h-10 w-10 items-center justify-center rounded-lg border border-gray-200 text-xl text-gray-700 hover:bg-gray-50"
          aria-label={isSidebarOpen ? 'Close navigation menu' : 'Open navigation menu'}
        >
          ☰
        </button>
        <div className="text-lg font-bold text-primary-700">HRMS</div>
        <div className="w-10" aria-hidden="true" />
      </header>

      {isSidebarOpen && (
        <button
          type="button"
          className="fixed inset-0 z-30 bg-gray-950/40 md:hidden"
          onClick={() => setIsSidebarOpen(false)}
          aria-label="Close sidebar overlay"
        />
      )}

      <aside
        className={[
          'fixed inset-y-0 left-0 z-40 flex w-64 flex-col border-r border-gray-200 bg-white shadow-xl transition-transform duration-200 md:translate-x-0 md:shadow-none',
          isSidebarOpen ? 'translate-x-0' : '-translate-x-full',
        ].join(' ')}
      >
        <div className="border-b border-gray-200 px-6 py-5">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-primary-600 text-lg font-bold text-white shadow-sm">
              HR
            </div>
            <div>
              <p className="text-lg font-bold text-gray-900">HRMS</p>
              <p className="text-xs text-gray-500">Human Resource System</p>
            </div>
          </div>
        </div>

        <nav className="flex-1 space-y-6 overflow-y-auto px-4 py-6" aria-label="Application navigation">
          {navigationGroups.map((group) => (
            <div key={group.title}>
              <p className="px-3 text-xs font-semibold uppercase tracking-[0.2em] text-gray-400">
                {group.title}
              </p>
              <div className="mt-3 space-y-1">
                {group.items.map((item) => (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    className={({ isActive }) => navLinkClassName(isActive)}
                  >
                    <span className="text-base" aria-hidden="true">
                      {item.icon}
                    </span>
                    <span>{item.label}</span>
                  </NavLink>
                ))}
              </div>
            </div>
          ))}
        </nav>

        <div className="border-t border-gray-200 p-4">
          <div className="rounded-2xl bg-gray-50 p-4">
            <p className="truncate text-sm font-semibold text-gray-900">{user.email}</p>
            <span className="mt-2 inline-flex rounded-full bg-primary-100 px-2.5 py-1 text-xs font-semibold text-primary-700">
              {ROLE_LABELS[user.role]}
            </span>
            <button
              type="button"
              onClick={() => void handleLogout()}
              disabled={isLoggingOut}
              className="mt-4 flex w-full items-center justify-center rounded-xl bg-primary-600 px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-primary-700 disabled:cursor-not-allowed disabled:bg-primary-300"
            >
              {isLoggingOut ? 'Signing out...' : 'Logout'}
            </button>
          </div>
        </div>
      </aside>

      <main className="min-h-screen md:pl-64">
        <div className="min-h-screen overflow-y-auto">
          <Outlet />
        </div>
      </main>
    </div>
  );
};
