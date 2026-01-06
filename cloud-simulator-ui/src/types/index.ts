// User roles for RBAC
export type UserRole = 'Admin' | 'Tester' | 'Viewer';

// User interface
export interface User {
  id: string;
  username: string;
  email: string;
  role: UserRole; // Primary role for permissions
  roles?: string[]; // All roles from backend
  fullName?: string;
  avatar?: string;
  createdAt?: string;
}

// Authentication interfaces
export interface AuthState {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
}

export interface LoginCredentials {
  username: string;
  password: string;
  rememberMe?: boolean;
}

export interface LoginResponse {
  user: User;
  token: string;
}

// Test configuration types
export type TestType = 'Load' | 'Stress' | 'Spike';
export type SchedulingPolicy = 'Round Robin' | 'First Fit' | 'Best Fit' | 'Least Loaded';

export interface TestConfiguration {
  id?: string;
  name: string;
  testType: TestType;
  requestsPerSecond: number;
  duration: number;
  stepIncrement?: number; // For stress tests
  vmCount: number;
  schedulingPolicy: SchedulingPolicy;
  realTimeMode?: boolean; // Enable real-time load testing
  applicationUrl?: string; // Target URL for real-time testing
  additionalParams?: Record<string, any>;
  createdBy?: string;
  createdAt?: string;
}

// Test configuration presets
export interface ConfigurationPreset {
  id: string;
  name: string;
  description: string;
  config: Partial<TestConfiguration>;
}

// Simulation results
export interface SimulationMetrics {
  totalRequests?: number;
  successfulRequests?: number;
  failedRequests?: number;
  averageResponseTime?: number;
  minResponseTime?: number;
  maxResponseTime?: number;
  throughput?: number;
  errorRate?: number;
  // Legacy fields for backwards compatibility
  avgResponseTime?: number;
  vmUtilization?: number;
  successRate?: number;
}

export interface TimeSeriesData {
  timestamp: string | number;
  responseTime: number;
  throughput: number;
  activeRequests: number;
  errorRate?: number;
}

export interface VMLoadData {
  vmId: string;
  load: number;
  requests?: number;
  requestsHandled?: number;
  cpuUsage?: number;
  memoryUsage?: number;
  status?: 'active' | 'idle';
}

export interface SimulationResult {
  id: string;
  configurationId: string;
  configurationName: string;
  testType: TestType | string;
  startTime: string;
  endTime: string;
  duration: number;
  metrics: SimulationMetrics;
  timeSeriesData: TimeSeriesData[];
  vmLoadData: VMLoadData[];
  status: 'Running' | 'Completed' | 'Failed' | 'running' | 'completed' | 'failed' | 'pending';
  createdBy?: string;
  errors?: string[];
}

// Dashboard KPI card
export interface KPICard {
  id: string;
  title: string;
  value: number | string;
  unit?: string;
  trend?: 'up' | 'down' | 'neutral';
  trendValue?: number;
  icon: string;
  color: string;
}

// Simulation status
export interface SimulationStatus {
  isRunning: boolean;
  progress: number;
  currentPhase: string;
  estimatedTimeRemaining?: number;
}

// API response wrapper
export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: string;
  message?: string;
}

// Notification types
export interface Notification {
  id: string;
  type: 'success' | 'error' | 'warning' | 'info';
  title: string;
  message: string;
  timestamp: string;
  read: boolean;
}

// Theme
export type Theme = 'light' | 'dark';
