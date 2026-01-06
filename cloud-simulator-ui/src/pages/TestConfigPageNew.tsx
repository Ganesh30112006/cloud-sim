import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { testService } from '../services/testService';
import { authService } from '../services/api';
import { TestMode, TestType, type TestRunRequest } from '../types/api.types';

export const TestConfigPage: React.FC = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  
  const [config, setConfig] = useState<TestRunRequest>({
    mode: TestMode.SIMULATION,
    testType: TestType.LOAD,
    applicationUrl: '',
    requestsPerSecond: 10,
    durationSeconds: 60,
    stepValue: 5,
    vmCpuCores: 4,
    vmMemoryMB: 4096
  });

  const user = authService.getCurrentUser();
  const canRunTests = authService.hasRole('ADMIN') || authService.hasRole('TESTER');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!canRunTests) {
      setError('You do not have permission to run tests');
      return;
    }

    // Validation
    if (config.mode === TestMode.REAL_TIME && !config.applicationUrl) {
      setError('Application URL is required for Real-Time mode');
      return;
    }

    if (config.mode === TestMode.REAL_TIME && 
        config.applicationUrl &&
        !config.applicationUrl.startsWith('http://') && 
        !config.applicationUrl.startsWith('https://')) {
      setError('Application URL must start with http:// or https://');
      return;
    }

    try {
      setLoading(true);
      const result = await testService.runTest(config);
      navigate(`/results?testId=${result.id}`);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to start test');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto">
      <h1 className="text-3xl font-bold mb-6">Configure Load Test</h1>

      {!canRunTests && (
        <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-4 py-3 rounded mb-6">
          ⚠️ You need TESTER or ADMIN role to run tests. Current role: {user?.roles?.join(', ')}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* Test Mode */}
        <Card className="p-6">
          <h2 className="text-xl font-semibold mb-4">Test Mode</h2>
          
          <div className="grid grid-cols-2 gap-4">
            <label className={`flex items-center p-4 border rounded cursor-pointer ${
              config.mode === TestMode.SIMULATION ? 'border-blue-500 bg-blue-50' : 'border-gray-300'
            }`}>
              <input
                type="radio"
                name="mode"
                value={TestMode.SIMULATION}
                checked={config.mode === TestMode.SIMULATION}
                onChange={(e) => setConfig({ ...config, mode: e.target.value as TestMode })}
                className="mr-3"
              />
              <div>
                <div className="font-semibold">Simulation</div>
                <div className="text-sm text-gray-600">Simulated performance (no HTTP calls)</div>
              </div>
            </label>

            <label className={`flex items-center p-4 border rounded cursor-pointer ${
              config.mode === TestMode.REAL_TIME ? 'border-blue-500 bg-blue-50' : 'border-gray-300'
            }`}>
              <input
                type="radio"
                name="mode"
                value={TestMode.REAL_TIME}
                checked={config.mode === TestMode.REAL_TIME}
                onChange={(e) => setConfig({ ...config, mode: e.target.value as TestMode })}
                className="mr-3"
              />
              <div>
                <div className="font-semibold">Real-Time</div>
                <div className="text-sm text-gray-600">Actual HTTP requests</div>
              </div>
            </label>
          </div>

          {config.mode === TestMode.REAL_TIME && (
            <div className="mt-4 p-4 bg-red-50 border border-red-200 rounded">
              <p className="text-red-800 font-semibold">⚠️ Warning</p>
              <p className="text-sm text-red-700">
                Real-time mode will send actual HTTP requests to the target URL. 
                Ensure you have permission to test this application.
              </p>
            </div>
          )}
        </Card>

        {/* Application URL (Real-Time only) */}
        {config.mode === TestMode.REAL_TIME && (
          <Card className="p-6">
            <h2 className="text-xl font-semibold mb-4">Target Application</h2>
            <Input
              label="Application URL *"
              type="text"
              value={config.applicationUrl}
              onChange={(e) => setConfig({ ...config, applicationUrl: e.target.value })}
              placeholder="https://example.com/api/endpoint"
              required
            />
            <p className="text-sm text-gray-600 mt-2">
              The URL that will receive load test traffic. Must start with http:// or https://
            </p>
          </Card>
        )}

        {/* Test Type */}
        <Card className="p-6">
          <h2 className="text-xl font-semibold mb-4">Test Type</h2>
          
          <div className="grid grid-cols-3 gap-4">
            {[
              { value: TestType.LOAD, label: 'Load Test', desc: 'Constant RPS' },
              { value: TestType.STRESS, label: 'Stress Test', desc: 'Gradual increase' },
              { value: TestType.SPIKE, label: 'Spike Test', desc: 'Sudden burst' }
            ].map(({ value, label, desc }) => (
              <label key={value} className={`flex flex-col p-4 border rounded cursor-pointer ${
                config.testType === value ? 'border-blue-500 bg-blue-50' : 'border-gray-300'
              }`}>
                <input
                  type="radio"
                  name="testType"
                  value={value}
                  checked={config.testType === value}
                  onChange={(e) => setConfig({ ...config, testType: e.target.value as TestType })}
                  className="mb-2"
                />
                <div className="font-semibold">{label}</div>
                <div className="text-sm text-gray-600">{desc}</div>
              </label>
            ))}
          </div>
        </Card>

        {/* Load Parameters */}
        <Card className="p-6">
          <h2 className="text-xl font-semibold mb-4">Load Parameters</h2>
          
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Requests Per Second (RPS)"
              type="number"
              min="1"
              max="1000"
              value={config.requestsPerSecond}
              onChange={(e) => setConfig({ ...config, requestsPerSecond: parseInt(e.target.value) })}
              required
            />
            
            <Input
              label="Duration (seconds)"
              type="number"
              min="1"
              max="3600"
              value={config.durationSeconds}
              onChange={(e) => setConfig({ ...config, durationSeconds: parseInt(e.target.value) })}
              required
            />

            {config.testType === TestType.STRESS && (
              <Input
                label="Step Increase (RPS per step)"
                type="number"
                min="0"
                value={config.stepValue || 0}
                onChange={(e) => setConfig({ ...config, stepValue: parseInt(e.target.value) })}
              />
            )}
          </div>
        </Card>

        {/* VM Configuration (Simulation Mode Only) */}
        {config.mode === TestMode.SIMULATION && (
          <Card className="p-6">
            <h2 className="text-xl font-semibold mb-4">Virtual Machine Configuration</h2>
            <p className="text-sm text-gray-600 mb-4">
              Configure VM resources to simulate capacity planning and utilization metrics
            </p>
            
            <div className="grid grid-cols-2 gap-4">
              <Input
                label="CPU Cores"
                type="number"
                min="1"
                max="32"
                value={config.vmCpuCores}
                onChange={(e) => setConfig({ ...config, vmCpuCores: parseInt(e.target.value) })}
                required
              />
              
              <Input
                label="Memory (MB)"
                type="number"
                min="512"
                max="65536"
                step="512"
                value={config.vmMemoryMB}
                onChange={(e) => setConfig({ ...config, vmMemoryMB: parseInt(e.target.value) })}
                required
              />
            </div>
            
            <div className="mt-3 p-3 bg-blue-50 border border-blue-200 rounded">
              <p className="text-sm text-blue-800">
                💡 <strong>Capacity Planning:</strong> Each CPU core can handle ~250 RPS. 
                With {config.vmCpuCores} cores, max capacity is ~{config.vmCpuCores * 250} RPS.
              </p>
            </div>
          </Card>
        )}

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded">
            {error}
          </div>
        )}

        {/* Submit */}
        <div className="flex gap-4">
          <Button
            type="submit"
            disabled={loading || !canRunTests}
            className="flex-1"
          >
            {loading ? 'Starting Test...' : 'Start Load Test'}
          </Button>
          
          <Button
            type="button"
            variant="secondary"
            onClick={() => navigate('/dashboard')}
          >
            Cancel
          </Button>
        </div>
      </form>
    </div>
  );
};
