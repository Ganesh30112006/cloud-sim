import axios from 'axios';
import type { TestConfiguration, SimulationResult, TimeSeriesData, VMLoadData } from '../types';
import { API_CONFIG } from '../utils/constants';
import { generateId } from '../utils/helpers';

// Utility function for delays
const sleep = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

/**
 * Simulator Service
 * Handles all simulator and load testing related API calls
 * Integrated with Spring Boot backend
 */
class SimulatorService {
  private api = axios.create({
    baseURL: API_CONFIG.BASE_URL,
    timeout: 120000, // 2 minutes for long-running tests
  });

  constructor() {
    // Add token interceptor
    this.api.interceptors.request.use((config) => {
      const token = localStorage.getItem('auth_token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    });
  }

  /**
   * Run a simulation/load test
   * If realTimeMode is enabled and URL is provided, uses backend
   * Otherwise falls back to mock simulation
   */
  async runSimulation(config: TestConfiguration): Promise<SimulationResult> {
    try {
      // If real-time mode with URL, use backend
      if (config.realTimeMode && config.applicationUrl) {
        const { testId } = await this.runRealTimeTest(config);
        return await this.pollTestStatus(testId);
      }

      // Otherwise use mock simulation (for demo purposes)
      return this.runMockSimulation(config);
    } catch (error) {
      if (axios.isAxiosError(error)) {
        throw new Error(error.response?.data?.message || 'Simulation failed');
      }
      throw error;
    }
  }

  /**
   * Run a real-time load test using the backend
   */
  private async runRealTimeTest(config: TestConfiguration): Promise<{ testId: number; status: string }> {
    const response = await this.api.post('/tests/run', {
      testType: config.testType.toUpperCase(), // LOAD, STRESS, SPIKE
      applicationUrl: config.applicationUrl,
      requestsPerSecond: config.requestsPerSecond,
      durationSeconds: config.duration,
      step: config.stepIncrement || 5,
    });

    return response.data;
  }

  /**
   * Get test results by ID from backend
   */
  async getTestResults(testId: number): Promise<SimulationResult> {
    const response = await this.api.get(`/results/${testId}`);
    const { testRun, metrics } = response.data;

    // Transform backend data to frontend format
    const timeSeriesData: TimeSeriesData[] = this.transformMetricsToTimeSeries(metrics);
    const vmLoadData: VMLoadData[] = this.generateVMLoadFromMetrics(metrics);

    return {
      id: testRun.id.toString(),
      configurationId: testRun.id.toString(),
      configurationName: `Test ${testRun.id}`,
      testType: testRun.testType,
      startTime: testRun.startedAt,
      endTime: testRun.completedAt || new Date().toISOString(),
      duration: testRun.durationSeconds,
      status: testRun.status.toLowerCase(),
      metrics: {
        totalRequests: testRun.totalRequests || 0,
        successfulRequests: testRun.successfulRequests || 0,
        failedRequests: testRun.failedRequests || 0,
        averageResponseTime: testRun.averageResponseTime || 0,
        minResponseTime: testRun.minResponseTime || 0,
        maxResponseTime: testRun.maxResponseTime || 0,
        throughput: testRun.throughput || 0,
        errorRate: testRun.totalRequests > 0 
          ? (testRun.failedRequests / testRun.totalRequests) * 100 
          : 0,
      },
      timeSeriesData,
      vmLoadData,
      errors: testRun.errorMessage ? [testRun.errorMessage] : [],
    };
  }

  /**
   * Poll test status until completion
   */
  async pollTestStatus(testId: number): Promise<SimulationResult> {
    const maxAttempts = 120;
    let attempts = 0;

    while (attempts < maxAttempts) {
      const result = await this.getTestResults(testId);
      
      if (result.status === 'completed' || result.status === 'failed') {
        return result;
      }

      await new Promise(resolve => setTimeout(resolve, 1000));
      attempts++;
    }

    throw new Error('Test polling timeout');
  }

  /**
   * Mock simulation for demo purposes
   */
  private async runMockSimulation(config: TestConfiguration): Promise<SimulationResult> {
    try {
      const startTime = new Date().toISOString();
      const duration = config.duration || 60;
      
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      const endTime = new Date(Date.now() + duration * 1000).toISOString();

      // Generate mock time series data
      const timeSeriesData: TimeSeriesData[] = this.generateMockTimeSeries(
        duration,
        config.testType
      );

      // Generate mock VM load data
      const vmLoadData: VMLoadData[] = this.generateMockVMLoad(config.vmCount);

      // Calculate metrics
      const avgResponseTime = timeSeriesData.reduce((sum, d) => sum + d.responseTime, 0) / timeSeriesData.length;
      const avgThroughput = timeSeriesData.reduce((sum, d) => sum + d.throughput, 0) / timeSeriesData.length;
      const totalRequests = timeSeriesData.reduce((sum, d) => sum + d.activeRequests, 0);
      const vmUtilization = vmLoadData.reduce((sum, v) => sum + v.load, 0) / vmLoadData.length;

      const result: SimulationResult = {
        id: generateId(),
        configurationId: config.id || generateId(),
        configurationName: config.name,
        testType: config.testType,
        startTime,
        endTime,
        duration,
        metrics: {
          avgResponseTime: Math.round(avgResponseTime),
          throughput: Math.round(avgThroughput),
          totalRequests,
          vmUtilization: Math.round(vmUtilization),
          successRate: 95 + Math.random() * 5,
          errorRate: Math.random() * 5,
        },
        timeSeriesData,
        vmLoadData,
        status: 'Completed',
        createdBy: 'current-user',
      };

      return result;

      // PRODUCTION CODE (uncomment when backend is ready):
      /*
      const response = await this.api.post<SimulationResult>('/simulation/run', config);
      return response.data;
      */
    } catch (error) {
      if (axios.isAxiosError(error)) {
        throw new Error(error.response?.data?.message || 'Simulation failed');
      }
      throw error;
    }
  }

  /**
   * Get all simulation results
   * TODO: Replace with actual API call
   */
  async getResults(): Promise<SimulationResult[]> {
    try {
      // Mock data (REMOVE IN PRODUCTION)
      await sleep(500);
      return [];

      // PRODUCTION CODE:
      /*
      const response = await this.api.get<SimulationResult[]>('/simulation/results');
      return response.data;
      */
    } catch (error) {
      throw new Error('Failed to fetch results');
    }
  }

  /**
   * Get a specific simulation result by ID
   * TODO: Replace with actual API call
   */
  async getResultById(_id: string): Promise<SimulationResult> {
    try {
      // PRODUCTION CODE:
      /*
      const response = await this.api.get<SimulationResult>(`/simulation/results/${id}`);
      return response.data;
      */
      throw new Error('Not implemented');
    } catch (error) {
      throw new Error('Failed to fetch result');
    }
  }

  /**
   * Delete a simulation result
   * TODO: Replace with actual API call
   */
  async deleteResult(_id: string): Promise<void> {
    try {
      // PRODUCTION CODE:
      /*
      await this.api.delete(`/simulation/results/${id}`);
      */
    } catch (error) {
      throw new Error('Failed to delete result');
    }
  }

  /**
   * Get simulation statistics
   * TODO: Replace with actual API call
   */
  async getStatistics(): Promise<any> {
    try {
      // PRODUCTION CODE:
      /*
      const response = await this.api.get('/simulation/statistics');
      return response.data;
      */
      throw new Error('Not implemented');
    } catch (error) {
      throw new Error('Failed to fetch statistics');
    }
  }

  /**
   * Generate mock time series data for demo
   * REMOVE IN PRODUCTION
   */
  private generateMockTimeSeries(duration: number, testType: string): TimeSeriesData[] {
    const dataPoints = Math.min(duration, 100); // Max 100 points
    const interval = duration / dataPoints;
    const data: TimeSeriesData[] = [];

    for (let i = 0; i < dataPoints; i++) {
      const timestamp = Date.now() + (i * interval * 1000);
      let responseTime = 50 + Math.random() * 100;
      let throughput = 80 + Math.random() * 40;
      let activeRequests = 10 + Math.random() * 20;

      // Adjust based on test type
      if (testType === 'Stress') {
        const factor = i / dataPoints;
        responseTime += factor * 200;
        throughput += factor * 50;
        activeRequests += factor * 30;
      } else if (testType === 'Spike') {
        if (i > dataPoints * 0.4 && i < dataPoints * 0.6) {
          responseTime += 300;
          throughput += 200;
          activeRequests += 50;
        }
      }

      data.push({
        timestamp,
        responseTime: Math.round(responseTime),
        throughput: Math.round(throughput),
        activeRequests: Math.round(activeRequests),
      });
    }

    return data;
  }

  /**
   * Generate mock VM load data for demo
   * REMOVE IN PRODUCTION
   */
  private generateMockVMLoad(vmCount: number): VMLoadData[] {
    const data: VMLoadData[] = [];

    for (let i = 0; i < vmCount; i++) {
      data.push({
        vmId: `VM-${i + 1}`,
        load: Math.round(30 + Math.random() * 60),
        requests: Math.round(100 + Math.random() * 500),
        cpuUsage: Math.round(20 + Math.random() * 70),
        memoryUsage: Math.round(30 + Math.random() * 60),
      });
    }

    return data;
  }

  /**
   * Transform request metrics to time series data
   */
  private transformMetricsToTimeSeries(metrics: any[]): TimeSeriesData[] {
    if (!metrics || metrics.length === 0) return [];

    const grouped = new Map<number, any[]>();
    metrics.forEach(metric => {
      const timestamp = new Date(metric.timestamp).getTime();
      const second = Math.floor(timestamp / 1000);
      if (!grouped.has(second)) grouped.set(second, []);
      grouped.get(second)!.push(metric);
    });

    return Array.from(grouped.entries())
      .sort(([a], [b]) => a - b)
      .map(([second, metrics]) => {
        const successCount = metrics.filter(m => m.success).length;
        const avgResponseTime = metrics.reduce((sum, m) => sum + m.responseTime, 0) / metrics.length;
        
        return {
          timestamp: new Date(second * 1000).toISOString(),
          responseTime: avgResponseTime,
          throughput: metrics.length,
          activeRequests: metrics.length,
          errorRate: ((metrics.length - successCount) / metrics.length) * 100,
        };
      });
  }

  /**
   * Generate VM load data from metrics
   */
  private generateVMLoadFromMetrics(metrics: any[]): VMLoadData[] {
    const vmCount = 4;
    return Array.from({ length: vmCount }, (_, i) => ({
      vmId: `VM-${i + 1}`,
      load: Math.random() * 80 + 20,
      requests: Math.floor(metrics.length / vmCount),
      cpuUsage: Math.random() * 80 + 20,
      memoryUsage: Math.random() * 70 + 30,
    }));
  }

  /**
   * Get user's test history
   */
  async getMyTests(): Promise<any[]> {
    const response = await this.api.get('/tests/my');
    return response.data;
  }

  /**
   * Get all tests (admin only)
   */
  async getAllTests(): Promise<any[]> {
    const response = await this.api.get('/tests/all');
    return response.data;
  }

  /**
   * Set authorization token for API calls
   */
  setAuthToken(token: string): void {
    this.api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  }

  /**
   * Remove authorization token
   */
  removeAuthToken(): void {
    delete this.api.defaults.headers.common['Authorization'];
  }
}

export const simulatorService = new SimulatorService();
