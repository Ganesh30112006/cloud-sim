import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { KPICard } from '../components/charts/KPICard';
import { testService } from '../services/testService';
import { authService } from '../services/api';
import type { TestRunResponse } from '../types/api.types';

export const DashboardPage: React.FC = () => {
  const navigate = useNavigate();
  const [tests, setTests] = useState<TestRunResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const isAdmin = authService.hasRole('ADMIN');

  useEffect(() => {
    loadTests();
  }, []);

  const loadTests = async () => {
    try {
      const data = isAdmin ? await testService.getAllTests() : await testService.getMyTests();
      setTests(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Failed to load tests:', error);
      setTests([]);
    } finally {
      setLoading(false);
    }
  };

  const completedTests = Array.isArray(tests) ? tests.filter(t => t.status === 'COMPLETED') : [];
  
  const calculateKPIs = () => {
    if (completedTests.length === 0) {
      return { avgResponseTime: 0, totalRequests: 0, successRate: 0, avgThroughput: 0 };
    }

    const avgResponseTime = completedTests.reduce((sum, t) => sum + (t.averageResponseTime || 0), 0) / completedTests.length;
    const totalRequests = completedTests.reduce((sum, t) => sum + (t.totalRequests || 0), 0);
    const totalSuccess = completedTests.reduce((sum, t) => sum + (t.successfulRequests || 0), 0);
    const successRate = totalRequests > 0 ? (totalSuccess / totalRequests) * 100 : 0;
    const avgThroughput = completedTests.reduce((sum, t) => sum + (t.throughput || 0), 0) / completedTests.length;

    return { avgResponseTime, totalRequests, successRate, avgThroughput };
  };

  const kpis = calculateKPIs();

  const getStatusBadge = (status: string) => {
    const colors = {
      PENDING: 'bg-gray-100 text-gray-800',
      RUNNING: 'bg-blue-100 text-blue-800',
      COMPLETED: 'bg-green-100 text-green-800',
      FAILED: 'bg-red-100 text-red-800',
      CANCELLED: 'bg-yellow-100 text-yellow-800'
    };
    return colors[status as keyof typeof colors] || colors.PENDING;
  };

  return (
    <div>
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-3xl font-bold">Dashboard</h1>
        <Button onClick={() => navigate('/test-config')}>
          + New Load Test
        </Button>
      </div>

      {/* KPIs */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <KPICard
          kpi={{
            id: '1',
            title: "Avg Response Time",
            value: kpis.avgResponseTime.toFixed(2),
            unit: "ms",
            trend: 'down',
            icon: "⚡",
            color: "blue"
          }}
        />
        <KPICard
          kpi={{
            id: '2',
            title: "Total Requests",
            value: kpis.totalRequests.toLocaleString(),
            icon: "📊",
            color: "green"
          }}
        />
        <KPICard
          kpi={{
            id: '3',
            title: "Success Rate",
            value: kpis.successRate.toFixed(1),
            unit: "%",
            trend: 'up',
            icon: "✅",
            color: "green"
          }}
        />
        <KPICard
          kpi={{
            id: '4',
            title: "Avg Throughput",
            value: kpis.avgThroughput.toFixed(1),
            unit: "RPS",
            icon: "🚀",
            color: "purple"
          }}
        />
      </div>

      {/* Recent Tests */}
      <Card className="p-6">
        <h2 className="text-xl font-semibold mb-4">
          {isAdmin ? 'All Test Runs' : 'My Test Runs'}
        </h2>

        {loading ? (
          <div className="text-center py-8">Loading...</div>
        ) : tests.length === 0 ? (
          <div className="text-center py-8 text-gray-500">
            No tests found. Create your first load test!
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">ID</th>
                  {isAdmin && <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">User</th>}
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Mode</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Type</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">RPS</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Duration</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Started</th>
                  <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Actions</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {tests.map((test) => (
                  <tr key={test.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 text-sm">{test.id}</td>
                    {isAdmin && <td className="px-4 py-3 text-sm">{test.username}</td>}
                    <td className="px-4 py-3 text-sm">
                      <span className={`px-2 py-1 rounded text-xs ${
                        test.mode === 'SIMULATION' ? 'bg-purple-100 text-purple-800' : 'bg-orange-100 text-orange-800'
                      }`}>
                        {test.mode}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-sm">{test.testType}</td>
                    <td className="px-4 py-3 text-sm">{test.requestsPerSecond}</td>
                    <td className="px-4 py-3 text-sm">{test.durationSeconds}s</td>
                    <td className="px-4 py-3 text-sm">
                      <span className={`px-2 py-1 rounded text-xs ${getStatusBadge(test.status)}`}>
                        {test.status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-sm">
                      {new Date(test.startedAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 text-sm">
                      {test.status === 'COMPLETED' && (
                        <Button
                          size="sm"
                          onClick={() => navigate(`/results?testId=${test.id}`)}
                        >
                          View
                        </Button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
};
