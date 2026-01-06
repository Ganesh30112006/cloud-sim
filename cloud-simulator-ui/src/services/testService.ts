import api from './api';
import type { 
  TestRunRequest, 
  TestRunResponse, 
  TestResultResponse
} from '../types/api.types';

export const testService = {
  /**
   * Execute a new load test
   */
  async runTest(config: TestRunRequest): Promise<TestRunResponse> {
    const response = await api.post<TestRunResponse>('/tests/run', config);
    return response.data;
  },

  /**
   * Get current user's test runs
   */
  async getMyTests(): Promise<TestRunResponse[]> {
    const response = await api.get<TestRunResponse[]>('/tests/my');
    return response.data || [];
  },

  /**
   * Get all test runs (ADMIN only)
   */
  async getAllTests(): Promise<TestRunResponse[]> {
    const response = await api.get<TestRunResponse[]>('/tests/all');
    return response.data || [];
  },

  /**
   * Get detailed test result
   */
  async getTestResult(testId: number): Promise<TestResultResponse> {
    const response = await api.get<TestResultResponse>(`/results/${testId}`);
    return response.data;
  },

  /**
   * Poll for test status updates
   */
  async pollTestStatus(testId: number, onUpdate: (test: TestRunResponse) => void, interval = 2000): Promise<() => void> {
    const poll = async () => {
      try {
        const tests = await this.getMyTests();
        const test = tests.find(t => t.id === testId);
        if (test) {
          onUpdate(test);
          
          // Stop polling if test is completed or failed
          if (test.status === 'COMPLETED' || test.status === 'FAILED') {
            clearInterval(intervalId);
          }
        }
      } catch (error) {
        console.error('Error polling test status:', error);
        clearInterval(intervalId);
      }
    };

    const intervalId = setInterval(poll, interval);
    poll(); // Initial call

    return () => clearInterval(intervalId);
  }
};
