import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import { Card, CardHeader, CardTitle, CardContent } from '../ui/Card';
import type { TimeSeriesData } from '../../types';
import { CHART_COLORS } from '../../utils/constants';

interface ResponseTimeChartProps {
  data: TimeSeriesData[];
  title?: string;
}

/**
 * Line chart for response time visualization
 */
export const ResponseTimeChart: React.FC<ResponseTimeChartProps> = ({ 
  data, 
  title = 'Response Time Over Time' 
}) => {
  const chartData = data.map(d => ({
    time: new Date(d.timestamp).toLocaleTimeString(),
    responseTime: d.responseTime,
    throughput: d.throughput,
  }));

  return (
    <Card>
      <CardHeader>
        <CardTitle>{title}</CardTitle>
      </CardHeader>
      <CardContent>
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" className="stroke-gray-300 dark:stroke-gray-700" />
            <XAxis 
              dataKey="time" 
              className="text-sm text-gray-600 dark:text-gray-400"
            />
            <YAxis 
              className="text-sm text-gray-600 dark:text-gray-400"
              label={{ value: 'ms', position: 'insideLeft' }}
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
              stroke={CHART_COLORS.primary} 
              strokeWidth={2}
              dot={false}
              name="Response Time (ms)"
            />
          </LineChart>
        </ResponsiveContainer>
      </CardContent>
    </Card>
  );
};
