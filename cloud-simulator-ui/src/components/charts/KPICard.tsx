import React from 'react';
import { motion } from 'framer-motion';
import { TrendingUp, TrendingDown, Minus } from 'lucide-react';
import { Card } from '../ui/Card';
import type { KPICard as KPICardType } from '../../types';
import { cn } from '../../utils/helpers';

interface KPICardProps {
  kpi: KPICardType;
  index?: number;
}

/**
 * Animated KPI Card component for dashboard
 */
export const KPICard: React.FC<KPICardProps> = ({ kpi, index = 0 }) => {
  const getTrendIcon = () => {
    if (!kpi.trend) return null;
    
    const iconClass = "w-4 h-4";
    
    switch (kpi.trend) {
      case 'up':
        return <TrendingUp className={cn(iconClass, "text-green-500")} />;
      case 'down':
        return <TrendingDown className={cn(iconClass, "text-red-500")} />;
      default:
        return <Minus className={cn(iconClass, "text-gray-500")} />;
    }
  };

  const getTrendColor = () => {
    switch (kpi.trend) {
      case 'up':
        return 'text-green-500';
      case 'down':
        return 'text-red-500';
      default:
        return 'text-gray-500';
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3, delay: index * 0.1 }}
    >
      <Card hover glass className="relative overflow-hidden">
        {/* Background gradient */}
        <div 
          className="absolute inset-0 opacity-10"
          style={{
            background: `linear-gradient(135deg, ${kpi.color} 0%, transparent 100%)`,
          }}
        />
        
        <div className="relative">
          {/* Header with icon */}
          <div className="flex items-start justify-between mb-4">
            <div
              className="p-3 rounded-lg"
              style={{ backgroundColor: `${kpi.color}20` }}
            >
              <div 
                className="text-2xl"
                style={{ color: kpi.color }}
              >
                {kpi.icon}
              </div>
            </div>
            
            {kpi.trend && (
              <div className="flex items-center gap-1">
                {getTrendIcon()}
                {kpi.trendValue !== undefined && (
                  <span className={cn("text-sm font-medium", getTrendColor())}>
                    {kpi.trendValue > 0 ? '+' : ''}{kpi.trendValue}%
                  </span>
                )}
              </div>
            )}
          </div>

          {/* Title */}
          <h3 className="text-sm font-medium text-gray-600 dark:text-gray-400 mb-2">
            {kpi.title}
          </h3>

          {/* Value */}
          <div className="flex items-baseline gap-2">
            <motion.span
              className="text-3xl font-bold text-gray-900 dark:text-white"
              initial={{ scale: 0.5 }}
              animate={{ scale: 1 }}
              transition={{ duration: 0.5, delay: index * 0.1 }}
            >
              {kpi.value}
            </motion.span>
            {kpi.unit && (
              <span className="text-sm text-gray-500 dark:text-gray-400">
                {kpi.unit}
              </span>
            )}
          </div>
        </div>
      </Card>
    </motion.div>
  );
};
