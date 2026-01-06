import { createBrowserRouter, Navigate } from 'react-router-dom';
import { MainLayout } from '../layouts/MainLayout';
import { LoginPage } from '../pages/LoginPage';
import { DashboardPage } from '../pages/DashboardPageNew';
import { TestConfigPage } from '../pages/TestConfigPageNew';
import { ResultsPage } from '../pages/ResultsPageNew';
import { ProtectedRoute } from './ProtectedRoute.tsx';

/**
 * Application routing configuration
 * Includes protected routes with RBAC
 */
export const router = createBrowserRouter([
  {
    path: '/login',
    element: <LoginPage />,
  },
  {
    path: '/',
    element: <ProtectedRoute />,
    children: [
      {
        element: <MainLayout />,
        children: [
          {
            index: true,
            element: <Navigate to="/dashboard" replace />,
          },
          {
            path: 'dashboard',
            element: <DashboardPage />,
          },
          {
            path: 'test-config',
            element: <TestConfigPage />,
          },
          {
            path: 'results',
            element: <ResultsPage />,
          },
        ],
      },
    ],
  },
  {
    path: '*',
    element: <Navigate to="/dashboard" replace />,
  },
]);
