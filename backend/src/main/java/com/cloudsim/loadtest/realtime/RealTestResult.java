package com.cloudsim.loadtest.realtime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of a real-time load test execution.
 * 
 * Contains aggregated metrics and detailed response time data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealTestResult {
    
    /**
     * Total number of HTTP requests sent
     */
    private long totalRequests;
    
    /**
     * Number of successful requests (2xx/3xx status codes)
     */
    private long successCount;
    
    /**
     * Number of failed requests (4xx/5xx, timeouts, network errors)
     */
    private long failureCount;
    
    /**
     * Average response time in milliseconds
     */
    private long avgResponseTime;
    
    /**
     * Minimum response time in milliseconds
     */
    private long minResponseTime;
    
    /**
     * Maximum response time in milliseconds
     */
    private long maxResponseTime;
    
    /**
     * List of all response times (in milliseconds) for detailed analysis
     * Can be used to calculate percentiles (P50, P95, P99)
     */
    @Builder.Default
    private List<Long> responseTimes = new ArrayList<>();
    
    /**
     * Calculates success rate as a percentage
     */
    public double getSuccessRate() {
        if (totalRequests == 0) {
            return 0.0;
        }
        return (successCount * 100.0) / totalRequests;
    }
    
    /**
     * Calculates the median response time (P50)
     */
    public long getMedianResponseTime() {
        return getPercentile(50);
    }
    
    /**
     * Calculates the 95th percentile response time
     */
    public long getP95ResponseTime() {
        return getPercentile(95);
    }
    
    /**
     * Calculates the 99th percentile response time
     */
    public long getP99ResponseTime() {
        return getPercentile(99);
    }
    
    /**
     * Calculates a specific percentile from response times
     */
    private long getPercentile(int percentile) {
        if (responseTimes == null || responseTimes.isEmpty()) {
            return 0;
        }
        
        List<Long> sorted = new ArrayList<>(responseTimes);
        Collections.sort(sorted);
        
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        index = Math.max(0, Math.min(index, sorted.size() - 1));
        
        return sorted.get(index);
    }
}
