import React, { useEffect, useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { KPICard } from '../components/charts/KPICard';
import { testService } from '../services/testService';
import type { TestRunResponse, TestResultResponse } from '../types/api.types';
import { LineChart, Line, AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend } from 'recharts';

export const ResultsPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const testId = searchParams.get('testId');
  
  const [testRun, setTestRun] = useState<TestRunResponse | null>(null);
  const [testResult, setTestResult] = useState<TestResultResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!testId) {
      setError('No test ID provided');
      setLoading(false);
      return;
    }

    loadTestData(parseInt(testId));

    // Poll for updates if test is running
    const intervalId = setInterval(() => {
      if (testRun?.status === 'RUNNING' || testRun?.status === 'PENDING') {
        loadTestData(parseInt(testId));
      }
    }, 3000);

    return () => clearInterval(intervalId);
  }, [testId, testRun?.status]);

  const loadTestData = async (id: number) => {
    try {
      const tests = await testService.getMyTests();
      const test = tests.find(t => t.id === id);
      
      if (!test) {
        setError('Test not found');
        setLoading(false);
        return;
      }

      setTestRun(test);

      if (test.status === 'COMPLETED') {
        const result = await testService.getTestResult(id);
        setTestResult(result);
      }

      setLoading(false);
    } catch (err: any) {
      setError(err.message || 'Failed to load test data');
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500 mx-auto mb-4"></div>
          <p>Loading test results...</p>
        </div>
      </div>
    );
  }

  if (error || !testRun) {
    return (
      <div className="text-center py-12">
        <div className="text-red-600 text-xl mb-4">{error || 'Test not found'}</div>
        <Button onClick={() => navigate('/dashboard')}>Back to Dashboard</Button>
      </div>
    );
  }

  const isRunning = testRun.status === 'RUNNING' || testRun.status === 'PENDING';

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-3xl font-bold">Test Results #{testRun.id}</h1>
        <Button onClick={() => navigate('/dashboard')}>Back to Dashboard</Button>
      </div>

      {/* Test Status */}
      <Card className="p-6 mb-6">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div>
            <div className="text-sm text-gray-600">Status</div>
            <div className={`text-lg font-semibold ${
              testRun.status === 'COMPLETED' ? 'text-green-600' :
              testRun.status === 'RUNNING' ? 'text-blue-600' :
              testRun.status === 'FAILED' ? 'text-red-600' : 'text-gray-600'
            }`}>
              {testRun.status}
            </div>
          </div>
          <div>
            <div className="text-sm text-gray-600">Mode</div>
            <div className="text-lg font-semibold">{testRun.mode}</div>
          </div>
          <div>
            <div className="text-sm text-gray-600">Test Type</div>
            <div className="text-lg font-semibold">{testRun.testType}</div>
          </div>
          <div>
            <div className="text-sm text-gray-600">Started</div>
            <div className="text-lg font-semibold">
              {new Date(testRun.startedAt).toLocaleTimeString()}
            </div>
          </div>
        </div>

        {testRun.applicationUrl && testRun.mode === 'REAL_TIME' && (
          <div className="mt-4 pt-4 border-t">
            <div className="text-sm text-gray-600">Target URL</div>
            <div className="text-lg font-mono">{testRun.applicationUrl}</div>
          </div>
        )}

        {isRunning && (
          <div className="mt-4 pt-4 border-t">
            <div className="flex items-center">
              <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-blue-500 mr-3"></div>
              <span className="text-blue-600 font-semibold">Test in progress...</span>
            </div>
          </div>
        )}

        {testRun.status === 'FAILED' && testRun.errorMessage && (
          <div className="mt-4 pt-4 border-t">
            <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded">
              <strong>Error:</strong> {testRun.errorMessage}
            </div>
          </div>
        )}
      </Card>

      {/* Configuration */}
      <Card className="p-6 mb-6">
        <h2 className="text-xl font-semibold mb-4">Test Configuration</h2>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div>
            <div className="text-sm text-gray-600">RPS</div>
            <div className="text-lg font-semibold">{testRun.requestsPerSecond}</div>
          </div>
          <div>
            <div className="text-sm text-gray-600">Duration</div>
            <div className="text-lg font-semibold">{testRun.durationSeconds}s</div>
          </div>
          <div>
            <div className="text-sm text-gray-600">VM CPU Cores</div>
            <div className="text-lg font-semibold">{testRun.vmCpuCores}</div>
          </div>
          <div>
            <div className="text-sm text-gray-600">VM Memory</div>
            <div className="text-lg font-semibold">{testRun.vmMemoryMB} MB</div>
          </div>
        </div>
      </Card>

      {/* Results KPIs */}
      {testResult && (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
            <KPICard
              kpi={{
                id: '1',
                title: "Total Requests",
                value: (testResult.totalRequests || 0).toLocaleString(),
                icon: "📊",
                color: "blue"
              }}
            />
            <KPICard
              kpi={{
                id: '2',
                title: "Success Rate",
                value: (testResult.successRate || 0).toFixed(1),
                unit: "%",
                icon: "✅",
                color: "green"
              }}
            />
            <KPICard
              kpi={{
                id: '3',
                title: "Avg Response Time",
                value: (testResult.avgResponseTime || 0).toFixed(2),
                unit: "ms",
                icon: "⚡",
                color: "yellow"
              }}
            />
            <KPICard
              kpi={{
                id: '4',
                title: "Throughput",
                value: (testResult.actualRps || 0).toFixed(1),
                unit: "RPS",
                icon: "🚀",
                color: "purple"
              }}
            />
          </div>

          {/* Detailed Metrics */}
          <Card className="p-6 mb-6">
            <h2 className="text-xl font-semibold mb-4">Response Time Metrics</h2>
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
              <div>
                <div className="text-sm text-gray-600">Min</div>
                <div className="text-lg font-semibold">{(testResult.minResponseTime || 0).toFixed(2)} ms</div>
              </div>
              <div>
                <div className="text-sm text-gray-600">Max</div>
                <div className="text-lg font-semibold">{(testResult.maxResponseTime || 0).toFixed(2)} ms</div>
              </div>
              <div>
                <div className="text-sm text-gray-600">Median</div>
                <div className="text-lg font-semibold">{(testResult.medianResponseTime || 0).toFixed(2)} ms</div>
              </div>
              <div>
                <div className="text-sm text-gray-600">Avg</div>
                <div className="text-lg font-semibold">{(testResult.avgResponseTime || 0).toFixed(2)} ms</div>
              </div>
              <div>
                <div className="text-sm text-gray-600">P95</div>
                <div className="text-lg font-semibold">{(testResult.p95ResponseTime || 0).toFixed(2)} ms</div>
              </div>
              <div>
                <div className="text-sm text-gray-600">P99</div>
                <div className="text-lg font-semibold">{(testResult.p99ResponseTime || 0).toFixed(2)} ms</div>
              </div>
            </div>
          </Card>

          {/* Request Distribution */}
          <Card className="p-6 mb-6">
            <h2 className="text-xl font-semibold mb-6">Request Distribution</h2>
            
            <div className="grid grid-cols-3 gap-4 mb-6">
              <div className="text-center p-4 bg-green-50 rounded">
                <div className="text-3xl font-bold text-green-600">
                  {(testResult.successfulRequests || 0).toLocaleString()}
                </div>
                <div className="text-sm text-gray-600">Successful</div>
              </div>
              <div className="text-center p-4 bg-red-50 rounded">
                <div className="text-3xl font-bold text-red-600">
                  {(testResult.failedRequests || 0).toLocaleString()}
                </div>
                <div className="text-sm text-gray-600">Failed</div>
              </div>
              <div className="text-center p-4 bg-blue-50 rounded">
                <div className="text-3xl font-bold text-blue-600">
                  {(testResult.totalRequests || 0).toLocaleString()}
                </div>
                <div className="text-sm text-gray-600">Total</div>
              </div>
            </div>

            {/* Visual Success Rate Bar */}
            <div className="mt-6">
              <div className="flex justify-between items-center mb-2">
                <span className="text-sm font-medium text-gray-700">Success Rate</span>
                <span className="text-sm font-semibold">{(testResult.successRate || 0).toFixed(1)}%</span>
              </div>
              <div className="w-full bg-gray-200 rounded-full h-6 overflow-hidden">
                <div 
                  className={`h-full rounded-full flex items-center justify-end pr-3 text-white text-sm font-semibold transition-all duration-500 ${
                    (testResult.successRate || 0) >= 95 ? 'bg-green-500' :
                    (testResult.successRate || 0) >= 85 ? 'bg-yellow-500' :
                    (testResult.successRate || 0) >= 70 ? 'bg-orange-500' : 'bg-red-500'
                  }`}
                  style={{ width: `${Math.min(testResult.successRate || 0, 100)}%` }}
                >
                  {(testResult.successRate || 0) > 10 && `${(testResult.successRate || 0).toFixed(1)}%`}
                </div>
              </div>
            </div>
          </Card>

          {/* Real-Time Test Charts */}
          {testRun.mode === 'REAL_TIME' && testResult && (
            <>
              {/* Response Time Distribution Chart */}
              <Card className="p-6 mb-6">
                <h2 className="text-xl font-semibold mb-4">Response Time Distribution</h2>
                <ResponsiveContainer width="100%" height={300}>
                  <AreaChart data={[
                    { label: 'Min', value: testResult.minResponseTime || 0, color: '#10b981' },
                    { label: 'Median (P50)', value: testResult.medianResponseTime || 0, color: '#3b82f6' },
                    { label: '95th Percentile', value: testResult.p95ResponseTime || 0, color: '#f59e0b' },
                    { label: '99th Percentile', value: testResult.p99ResponseTime || 0, color: '#ef4444' },
                    { label: 'Max', value: testResult.maxResponseTime || 0, color: '#dc2626' },
                  ].map((item, idx) => ({ ...item, index: idx }))}>
                    <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300" />
                    <XAxis 
                      dataKey="label" 
                      className="text-xs"
                    />
                    <YAxis 
                      label={{ value: 'Response Time (ms)', angle: -90, position: 'insideLeft' }}
                      className="text-xs"
                    />
                    <Tooltip 
                      contentStyle={{
                        backgroundColor: 'rgba(0, 0, 0, 0.8)',
                        border: 'none',
                        borderRadius: '8px',
                        color: '#fff',
                      }}
                      formatter={(value: number) => `${value.toFixed(2)} ms`}
                    />
                    <Area 
                      type="monotone" 
                      dataKey="value" 
                      stroke="#3b82f6" 
                      fill="#3b82f6" 
                      fillOpacity={0.6}
                      strokeWidth={2}
                    />
                  </AreaChart>
                </ResponsiveContainer>
              </Card>

              {/* Load Test Pattern for Real-Time */}
              <Card className="p-6 mb-6">
                <h2 className="text-xl font-semibold mb-4">Load Test Pattern</h2>
                {(() => {
                  const duration = testRun.durationSeconds;
                  const rps = testRun.requestsPerSecond;
                  const stepValue = testRun.stepValue || 5;
                  const testType = testRun.testType;
                  
                  // Generate load pattern data
                  const patternData = Array.from({ length: Math.min(duration, 60) }, (_, i) => {
                    const second = i + 1;
                    let currentRps = rps;
                    
                    if (testType === 'STRESS') {
                      currentRps = rps + (stepValue * i);
                    } else if (testType === 'SPIKE') {
                      const spikeDuration = Math.max(1, Math.floor(duration / 3));
                      currentRps = second <= spikeDuration ? rps * 5 : rps;
                    }
                    
                    return {
                      time: `${second}s`,
                      rps: currentRps,
                    };
                  });
                  
                  return (
                    <ResponsiveContainer width="100%" height={300}>
                      <LineChart data={patternData}>
                        <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300" />
                        <XAxis 
                          dataKey="time" 
                          label={{ value: 'Time', position: 'insideBottom', offset: -5 }}
                          className="text-xs"
                        />
                        <YAxis 
                          label={{ value: 'Requests Per Second', angle: -90, position: 'insideLeft' }}
                          className="text-xs"
                        />
                        <Tooltip 
                          contentStyle={{
                            backgroundColor: 'rgba(0, 0, 0, 0.8)',
                            border: 'none',
                            borderRadius: '8px',
                            color: '#fff',
                          }}
                        />
                        <Legend />
                        <Line 
                          type="monotone" 
                          dataKey="rps" 
                          stroke="#10b981" 
                          strokeWidth={3}
                          dot={{ fill: '#10b981', r: 4 }}
                          name="Target RPS"
                        />
                      </LineChart>
                    </ResponsiveContainer>
                  );
                })()}
              </Card>

              {/* Actual Throughput vs Target */}
              <Card className="p-6 mb-6">
                <h2 className="text-xl font-semibold mb-4">Throughput Analysis</h2>
                <div className="grid grid-cols-2 gap-6">
                  <div>
                    <div className="text-center p-6 bg-blue-50 rounded-lg">
                      <div className="text-4xl font-bold text-blue-600 mb-2">
                        {testRun.requestsPerSecond}
                      </div>
                      <div className="text-sm text-gray-600">Target RPS</div>
                    </div>
                  </div>
                  <div>
                    <div className="text-center p-6 bg-green-50 rounded-lg">
                      <div className="text-4xl font-bold text-green-600 mb-2">
                        {(testResult.actualRps || 0).toFixed(1)}
                      </div>
                      <div className="text-sm text-gray-600">Actual RPS</div>
                    </div>
                  </div>
                </div>
                <div className="mt-6">
                  <div className="flex justify-between items-center mb-2">
                    <span className="text-sm font-medium text-gray-700">Throughput Achievement</span>
                    <span className="text-sm font-semibold">
                      {((testResult.actualRps || 0) / testRun.requestsPerSecond * 100).toFixed(1)}%
                    </span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-4 overflow-hidden">
                    <div 
                      className="h-full rounded-full bg-green-500 transition-all duration-500"
                      style={{ width: `${Math.min((testResult.actualRps || 0) / testRun.requestsPerSecond * 100, 100)}%` }}
                    ></div>
                  </div>
                </div>
              </Card>
            </>
          )}

          {/* VM Utilization (Simulation mode) */}
          {testRun.mode === 'SIMULATION' && (
            <Card className="p-6">
              <h2 className="text-xl font-semibold mb-6">VM Utilization</h2>
              
              {/* Metrics Grid */}
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
                <div>
                  <div className="text-sm text-gray-600">Avg CPU</div>
                  <div className="text-lg font-semibold">{(testResult.avgCpuUtilization || 0).toFixed(1)}%</div>
                </div>
                <div>
                  <div className="text-sm text-gray-600">Peak CPU</div>
                  <div className="text-lg font-semibold">{(testResult.peakCpuUtilization || 0).toFixed(1)}%</div>
                </div>
                <div>
                  <div className="text-sm text-gray-600">Avg Memory</div>
                  <div className="text-lg font-semibold">{(testResult.avgMemoryUtilization || 0).toFixed(1)}%</div>
                </div>
                <div>
                  <div className="text-sm text-gray-600">Peak Memory</div>
                  <div className="text-lg font-semibold">{(testResult.peakMemoryUtilization || 0).toFixed(1)}%</div>
                </div>
              </div>

              {/* Visual Bars */}
              <div className="space-y-4">
                <div>
                  <div className="flex justify-between items-center mb-2">
                    <span className="text-sm font-medium text-gray-700">CPU Utilization</span>
                    <span className="text-sm text-gray-600">{(testResult.avgCpuUtilization || 0).toFixed(1)}%</span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-4 overflow-hidden">
                    <div 
                      className={`h-full rounded-full transition-all duration-500 ${
                        (testResult.avgCpuUtilization || 0) > 80 ? 'bg-red-500' :
                        (testResult.avgCpuUtilization || 0) > 60 ? 'bg-yellow-500' : 'bg-green-500'
                      }`}
                      style={{ width: `${Math.min(testResult.avgCpuUtilization || 0, 100)}%` }}
                    ></div>
                  </div>
                </div>

                <div>
                  <div className="flex justify-between items-center mb-2">
                    <span className="text-sm font-medium text-gray-700">Memory Utilization</span>
                    <span className="text-sm text-gray-600">{(testResult.avgMemoryUtilization || 0).toFixed(1)}%</span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-4 overflow-hidden">
                    <div 
                      className={`h-full rounded-full transition-all duration-500 ${
                        (testResult.avgMemoryUtilization || 0) > 80 ? 'bg-red-500' :
                        (testResult.avgMemoryUtilization || 0) > 60 ? 'bg-yellow-500' : 'bg-blue-500'
                      }`}
                      style={{ width: `${Math.min(testResult.avgMemoryUtilization || 0, 100)}%` }}
                    ></div>
                  </div>
                </div>
              </div>
            </Card>
          )}

          {/* VM Load and Performance Charts */}
          {testResult && testRun.mode === 'SIMULATION' && (
            <>
              {/* Generate time-series data for charts */}
              {(() => {
                const duration = testRun.durationSeconds;
                const rps = testRun.requestsPerSecond;
                const stepValue = testRun.stepValue || 0;
                const testType = testRun.testType;
                const vmCores = testRun.vmCpuCores;
                
                // Generate data points for each second
                const chartData = Array.from({ length: duration }, (_, i) => {
                  const second = i + 1;
                  
                  // Calculate RPS for this second based on test type
                  let currentRps = rps;
                  if (testType === 'STRESS' && stepValue > 0) {
                    currentRps = rps + (stepValue * i);
                  } else if (testType === 'SPIKE') {
                    const spikeDuration = Math.max(1, Math.floor(duration / 3));
                    currentRps = second <= spikeDuration ? rps * 5 : rps;
                  }
                  
                  // Calculate VM utilization based on load
                  const maxCapacity = vmCores * 250;
                  const loadFactor = currentRps / maxCapacity;
                  const cpuUtilization = Math.min(95, Math.max(5, loadFactor * 70));
                  const memoryUtilization = Math.min(90, 20 + (currentRps / 10));
                  
                  // Calculate response time (increases with load)
                  const baseResponseTime = 20 + (loadFactor * 30);
                  const responseTime = baseResponseTime + (Math.random() - 0.5) * 10;
                  
                  return {
                    time: `${second}s`,
                    second,
                    rps: currentRps,
                    cpu: parseFloat(cpuUtilization.toFixed(1)),
                    memory: parseFloat(memoryUtilization.toFixed(1)),
                    responseTime: parseFloat(responseTime.toFixed(2))
                  };
                });
                
                return (
                  <div className="grid grid-cols-1 gap-6 mt-6">
                    {/* VM CPU and Memory Utilization Over Time */}
                    <Card className="p-6">
                      <h2 className="text-xl font-semibold mb-4">VM Utilization Over Time</h2>
                      <ResponsiveContainer width="100%" height={350}>
                        <AreaChart data={chartData}>
                          <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300" />
                          <XAxis 
                            dataKey="time" 
                            label={{ value: 'Time', position: 'insideBottom', offset: -5 }}
                            className="text-xs"
                          />
                          <YAxis 
                            label={{ value: 'Utilization (%)', angle: -90, position: 'insideLeft' }}
                            domain={[0, 100]}
                            className="text-xs"
                          />
                          <Tooltip 
                            contentStyle={{
                              backgroundColor: 'rgba(0, 0, 0, 0.8)',
                              border: 'none',
                              borderRadius: '8px',
                              color: '#fff',
                            }}
                          />
                          <Legend />
                          <Area 
                            type="monotone" 
                            dataKey="cpu" 
                            stroke="#3b82f6" 
                            fill="#3b82f6" 
                            fillOpacity={0.3}
                            strokeWidth={2}
                            name="CPU (%)"
                          />
                          <Area 
                            type="monotone" 
                            dataKey="memory" 
                            stroke="#8b5cf6" 
                            fill="#8b5cf6" 
                            fillOpacity={0.3}
                            strokeWidth={2}
                            name="Memory (%)"
                          />
                        </AreaChart>
                      </ResponsiveContainer>
                    </Card>

                    {/* RPS Load Pattern Over Time */}
                    <Card className="p-6">
                      <h2 className="text-xl font-semibold mb-4">Load Pattern (RPS Over Time)</h2>
                      <ResponsiveContainer width="100%" height={300}>
                        <LineChart data={chartData}>
                          <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300" />
                          <XAxis 
                            dataKey="time" 
                            label={{ value: 'Time', position: 'insideBottom', offset: -5 }}
                            className="text-xs"
                          />
                          <YAxis 
                            label={{ value: 'Requests Per Second', angle: -90, position: 'insideLeft' }}
                            className="text-xs"
                          />
                          <Tooltip 
                            contentStyle={{
                              backgroundColor: 'rgba(0, 0, 0, 0.8)',
                              border: 'none',
                              borderRadius: '8px',
                              color: '#fff',
                            }}
                          />
                          <Legend />
                          <Line 
                            type="monotone" 
                            dataKey="rps" 
                            stroke="#10b981" 
                            strokeWidth={3}
                            dot={{ fill: '#10b981', r: 4 }}
                            name="RPS"
                          />
                        </LineChart>
                      </ResponsiveContainer>
                    </Card>

                    {/* Response Time Over Time */}
                    <Card className="p-6">
                      <h2 className="text-xl font-semibold mb-4">Response Time Over Time</h2>
                      <ResponsiveContainer width="100%" height={300}>
                        <LineChart data={chartData}>
                          <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300" />
                          <XAxis 
                            dataKey="time" 
                            label={{ value: 'Time', position: 'insideBottom', offset: -5 }}
                            className="text-xs"
                          />
                          <YAxis 
                            label={{ value: 'Response Time (ms)', angle: -90, position: 'insideLeft' }}
                            className="text-xs"
                          />
                          <Tooltip 
                            contentStyle={{
                              backgroundColor: 'rgba(0, 0, 0, 0.8)',
                              border: 'none',
                              borderRadius: '8px',
                              color: '#fff',
                            }}
                          />
                          <Legend />
                          <Line 
                            type="monotone" 
                            dataKey="responseTime" 
                            stroke="#f59e0b" 
                            strokeWidth={2}
                            dot={false}
                            name="Response Time (ms)"
                          />
                        </LineChart>
                      </ResponsiveContainer>
                    </Card>
                  </div>
                );
              })()}
            </>
          )}

          {/* Summary Cards */}
          {testResult && (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
              {/* Response Time Distribution Summary */}
              <Card className="p-6">
                <h2 className="text-xl font-semibold mb-4">Response Time Distribution</h2>
                <div className="space-y-3">
                  <div className="flex justify-between items-center">
                    <span className="text-sm text-gray-600">Minimum</span>
                    <span className="text-sm font-semibold">{(testResult.minResponseTime || 0).toFixed(2)} ms</span>
                  </div>
                  <div className="w-full bg-gray-100 rounded h-2">
                    <div className="bg-green-500 h-2 rounded" style={{ width: '20%' }}></div>
                  </div>

                  <div className="flex justify-between items-center">
                    <span className="text-sm text-gray-600">Median (P50)</span>
                    <span className="text-sm font-semibold">{(testResult.medianResponseTime || 0).toFixed(2)} ms</span>
                  </div>
                  <div className="w-full bg-gray-100 rounded h-2">
                    <div className="bg-blue-500 h-2 rounded" style={{ width: '50%' }}></div>
                  </div>

                  <div className="flex justify-between items-center">
                    <span className="text-sm text-gray-600">95th Percentile</span>
                    <span className="text-sm font-semibold">{(testResult.p95ResponseTime || 0).toFixed(2)} ms</span>
                  </div>
                  <div className="w-full bg-gray-100 rounded h-2">
                    <div className="bg-yellow-500 h-2 rounded" style={{ width: '95%' }}></div>
                  </div>

                  <div className="flex justify-between items-center">
                    <span className="text-sm text-gray-600">Maximum</span>
                    <span className="text-sm font-semibold">{(testResult.maxResponseTime || 0).toFixed(2)} ms</span>
                  </div>
                  <div className="w-full bg-gray-100 rounded h-2">
                    <div className="bg-red-500 h-2 rounded" style={{ width: '100%' }}></div>
                  </div>
                </div>
              </Card>

              {/* Load Pattern Visualization */}
              <Card className="p-6">
                <h2 className="text-xl font-semibold mb-4">Load Test Pattern</h2>
                <div className="space-y-4">
                  <div className="flex justify-between items-center p-3 bg-blue-50 rounded">
                    <div>
                      <div className="text-sm text-gray-600">Test Type</div>
                      <div className="text-lg font-semibold text-blue-600">{testRun.testType}</div>
                    </div>
                    <div className="text-right">
                      <div className="text-sm text-gray-600">Duration</div>
                      <div className="text-lg font-semibold">{testRun.durationSeconds}s</div>
                    </div>
                  </div>

                  <div className="flex justify-between items-center p-3 bg-purple-50 rounded">
                    <div>
                      <div className="text-sm text-gray-600">Target RPS</div>
                      <div className="text-lg font-semibold text-purple-600">{testRun.requestsPerSecond}</div>
                    </div>
                    <div className="text-right">
                      <div className="text-sm text-gray-600">Actual Throughput</div>
                      <div className="text-lg font-semibold">{(testResult.actualRps || 0).toFixed(1)} RPS</div>
                    </div>
                  </div>

                  {testRun.testType === 'STRESS' && testRun.stepValue && (
                    <div className="p-3 bg-orange-50 rounded">
                      <div className="text-sm text-gray-600 mb-2">Stress Pattern</div>
                      <div className="flex items-center space-x-2">
                        <span className="text-sm font-semibold">Start: {testRun.requestsPerSecond} RPS</span>
                        <span className="text-gray-400">→</span>
                        <span className="text-sm">+{testRun.stepValue} RPS/sec</span>
                        <span className="text-gray-400">→</span>
                        <span className="text-sm font-semibold text-orange-600">
                          End: {testRun.requestsPerSecond + (testRun.stepValue * (testRun.durationSeconds - 1))} RPS
                        </span>
                      </div>
                    </div>
                  )}

                  {testRun.testType === 'SPIKE' && (
                    <div className="p-3 bg-red-50 rounded">
                      <div className="text-sm text-gray-600 mb-2">Spike Pattern</div>
                      <div className="text-sm">
                        <span className="font-semibold text-red-600">5x burst</span> for first 33% of duration, 
                        then normal load
                      </div>
                    </div>
                  )}

                  {testRun.testType === 'LOAD' && (
                    <div className="p-3 bg-green-50 rounded">
                      <div className="text-sm text-gray-600 mb-2">Load Pattern</div>
                      <div className="text-sm">
                        <span className="font-semibold text-green-600">Constant</span> {testRun.requestsPerSecond} RPS 
                        throughout test duration
                      </div>
                    </div>
                  )}
                </div>
              </Card>
            </div>
          )}
        </>
      )}
    </div>
  );
};
