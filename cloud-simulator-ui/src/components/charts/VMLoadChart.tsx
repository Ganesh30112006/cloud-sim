import React from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend, Cell } from 'recharts';
import { Card, CardHeader, CardTitle, CardContent } from '../ui/Card';
import type { VMLoadData } from '../../types';
import { CHART_COLORS } from '../../utils/constants';

interface VMLoadChartProps {
  data: VMLoadData[];
  title?: string;
}

/**
 * Bar chart for VM load distribution
 */
export const VMLoadChart: React.FC<VMLoadChartProps> = ({ 
  data, 
  title = 'VM Load Distribution' 
}) => {
  const chartData = data.map(vm => ({
    name: vm.vmId,
    load: vm.load,
    cpu: vm.cpuUsage,
    memory: vm.memoryUsage,
  }));

  const getBarColor = (load: number) => {
    if (load > 80) return CHART_COLORS.danger;
    if (load > 60) return CHART_COLORS.warning;
    return CHART_COLORS.success;
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>{title}</CardTitle>
      </CardHeader>
      <CardContent>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300 dark:stroke-gray-700" />
            <XAxis 
              dataKey="name" 
              className="text-sm text-gray-600 dark:text-gray-400"
            />
            <YAxis 
              className="text-sm text-gray-600 dark:text-gray-400"
              label={{ value: '%', position: 'insideLeft' }}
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
            <Bar dataKey="load" name="Load (%)" radius={[8, 8, 0, 0]}>
              {chartData.map((entry, index) => (
                <Cell key={`cell-${index}`} fill={getBarColor(entry.load)} />
              ))}
            </Bar>
            <Bar dataKey="cpu" name="CPU (%)" fill={CHART_COLORS.info} radius={[8, 8, 0, 0]} />
            <Bar dataKey="memory" name="Memory (%)" fill={CHART_COLORS.secondary} radius={[8, 8, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
};
