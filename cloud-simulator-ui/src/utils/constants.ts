import type { ConfigurationPreset, UserRole } from '../types';

/**
 * API configuration
 */
export const API_CONFIG = {
  BASE_URL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  TIMEOUT: 30000,
  RETRY_ATTEMPTS: 3,
};

/**
 * Local storage keys
 */
export const STORAGE_KEYS = {
  AUTH_TOKEN: 'cloud_simulator_token',
  USER_DATA: 'cloud_simulator_user',
  THEME: 'cloud_simulator_theme',
  REMEMBER_ME: 'cloud_simulator_remember',
  SAVED_CONFIGS: 'cloud_simulator_configs',
};

/**
 * Role permissions mapping
 */
export const ROLE_PERMISSIONS: Record<UserRole, string[]> = {
  Admin: [
    'view_dashboard',
    'create_test',
    'run_test',
    'view_results',
    'manage_users',
    'configure_system',
    'delete_results',
    'export_data',
  ],
  Tester: [
    'view_dashboard',
    'create_test',
    'run_test',
    'view_results',
    'export_data',
  ],
  Viewer: [
    'view_dashboard',
    'view_results',
  ],
};

/**
 * Test configuration presets
 */
export const TEST_PRESETS: ConfigurationPreset[] = [
  {
    id: 'light-load',
    name: 'Light Load Test',
    description: 'Basic load test with moderate traffic',
    config: {
      testType: 'Load',
      requestsPerSecond: 100,
      duration: 300,
      vmCount: 3,
      schedulingPolicy: 'Round Robin',
    },
  },
  {
    id: 'medium-load',
    name: 'Medium Load Test',
    description: 'Standard load test with average traffic',
    config: {
      testType: 'Load',
      requestsPerSecond: 500,
      duration: 600,
      vmCount: 5,
      schedulingPolicy: 'Least Loaded',
    },
  },
  {
    id: 'heavy-load',
    name: 'Heavy Load Test',
    description: 'Intensive load test with high traffic',
    config: {
      testType: 'Load',
      requestsPerSecond: 1000,
      duration: 900,
      vmCount: 10,
      schedulingPolicy: 'Least Loaded',
    },
  },
  {
    id: 'stress-test',
    name: 'Stress Test',
    description: 'Gradually increasing load to find limits',
    config: {
      testType: 'Stress',
      requestsPerSecond: 100,
      duration: 600,
      stepIncrement: 50,
      vmCount: 8,
      schedulingPolicy: 'Best Fit',
    },
  },
  {
    id: 'spike-test',
    name: 'Spike Test',
    description: 'Sudden traffic spike simulation',
    config: {
      testType: 'Spike',
      requestsPerSecond: 2000,
      duration: 300,
      vmCount: 15,
      schedulingPolicy: 'First Fit',
    },
  },
];

/**
 * Chart color schemes
 */
export const CHART_COLORS = {
  primary: '#0ea5e9',
  secondary: '#a855f7',
  success: '#10b981',
  warning: '#f59e0b',
  danger: '#ef4444',
  info: '#06b6d4',
  gradient: [
    '#0ea5e9',
    '#7dd3fc',
    '#a855f7',
    '#c084fc',
    '#10b981',
    '#34d399',
  ],
};

/**
 * Default test configuration values
 */
export const DEFAULT_TEST_CONFIG = {
  testType: 'Load' as const,
  requestsPerSecond: 100,
  duration: 300,
  stepIncrement: 50,
  vmCount: 3,
  schedulingPolicy: 'Round Robin' as const,
};

/**
 * Validation rules
 */
export const VALIDATION_RULES = {
  requestsPerSecond: {
    min: 1,
    max: 10000,
  },
  duration: {
    min: 10,
    max: 3600,
  },
  vmCount: {
    min: 1,
    max: 100,
  },
  stepIncrement: {
    min: 1,
    max: 1000,
  },
};

/**
 * Time range options for dashboard
 */
export const TIME_RANGES = [
  { label: 'Last Hour', value: 3600 },
  { label: 'Last 6 Hours', value: 21600 },
  { label: 'Last 24 Hours', value: 86400 },
  { label: 'Last 7 Days', value: 604800 },
  { label: 'Last 30 Days', value: 2592000 },
];

/**
 * Refresh intervals for real-time data
 */
export const REFRESH_INTERVALS = {
  FAST: 1000,
  MEDIUM: 5000,
  SLOW: 10000,
};

/**
 * Mock user credentials for demo (REMOVE IN PRODUCTION)
 */
export const MOCK_USERS = [
  {
    username: 'admin',
    password: 'admin123',
    role: 'Admin' as UserRole,
    fullName: 'Admin User',
    email: 'admin@cloudsim.com',
  },
  {
    username: 'tester',
    password: 'tester123',
    role: 'Tester' as UserRole,
    fullName: 'Test Engineer',
    email: 'tester@cloudsim.com',
  },
  {
    username: 'viewer',
    password: 'viewer123',
    role: 'Viewer' as UserRole,
    fullName: 'View Only User',
    email: 'viewer@cloudsim.com',
  },
];

/**
 * Application metadata
 */
export const APP_METADATA = {
  name: 'Cloud Simulator',
  version: '1.0.0',
  description: 'Enterprise Cloud Load Testing Platform',
  author: 'Cloud Simulator Team',
};
