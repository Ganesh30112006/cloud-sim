// ========================================
// AUTHENTICATION TYPES
// ========================================

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  role?: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  id?: number; // Optional since backend might not return it
  username: string;
  email: string;
  roles: string[];
}

export interface User {
  id: number;
  username: string;
  email: string;
  roles: string[];
}

// ========================================
// TEST CONFIGURATION TYPES
// ========================================

export const TestMode = {
  SIMULATION: 'SIMULATION',
  REAL_TIME: 'REAL_TIME'
} as const;
export type TestMode = typeof TestMode[keyof typeof TestMode];

export const TestType = {
  LOAD: 'LOAD',
  STRESS: 'STRESS',
  SPIKE: 'SPIKE'
} as const;
export type TestType = typeof TestType[keyof typeof TestType];

export const TestStatus = {
  PENDING: 'PENDING',
  RUNNING: 'RUNNING',
  COMPLETED: 'COMPLETED',
  FAILED: 'FAILED',
  CANCELLED: 'CANCELLED'
} as const;
export type TestStatus = typeof TestStatus[keyof typeof TestStatus];

export interface TestRunRequest {
  mode: TestMode;
  testType: TestType;
  applicationUrl?: string;
  requestsPerSecond: number;
  durationSeconds: number;
  stepValue?: number;
  vmCpuCores: number;
  vmMemoryMB: number;
}

export interface TestRunResponse {
  id: number;
  username: string;
  mode: TestMode;
  testType: TestType;
  applicationUrl?: string;
  requestsPerSecond: number;
  durationSeconds: number;
  stepValue?: number;
  vmCpuCores: number;
  vmMemoryMB: number;
  status: TestStatus;
  startedAt: string;
  completedAt?: string;
  totalRequests?: number;
  successfulRequests?: number;
  failedRequests?: number;
  averageResponseTime?: number;
  throughput?: number;
  errorMessage?: string;
}

export interface TestResultResponse {
  id: number;
  testRunId: number;
  totalRequests: number;
  successfulRequests: number;
  failedRequests: number;
  successRate: number;
  avgResponseTime: number;
  minResponseTime: number;
  maxResponseTime: number;
  medianResponseTime: number;
  p95ResponseTime: number;
  p99ResponseTime: number;
  actualRps: number;
  avgCpuUtilization: number;
  avgMemoryUtilization: number;
  peakCpuUtilization: number;
  peakMemoryUtilization: number;
  errorMessage?: string;
}

// ========================================
// API RESPONSE TYPES
// ========================================

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
}

// ========================================
// CHART DATA TYPES
// ========================================

export interface ChartDataPoint {
  timestamp: string | number;
  value: number;
  label?: string;
}

export interface ResponseTimeChartData {
  labels: string[];
  datasets: {
    label: string;
    data: number[];
    borderColor: string;
    backgroundColor: string;
  }[];
}
