package com.cloudsim.loadtest.realtime;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe metrics collector for real-time load testing.
 * 
 * Aggregates request results from multiple threads without blocking.
 * Uses lock-free data structures for maximum throughput.
 */
@Slf4j
public class RealMetricsCollector {
    
    // Atomic counters for thread-safe operations
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong successCount = new AtomicLong(0);
    private final AtomicLong failureCount = new AtomicLong(0);
    private final AtomicLong totalResponseTime = new AtomicLong(0);
    
    // Thread-safe collection for individual response times
    private final ConcurrentLinkedQueue<Long> responseTimes = new ConcurrentLinkedQueue<>();
    
    // Min/Max tracking (requires synchronization for accuracy)
    private volatile long minResponseTime = Long.MAX_VALUE;
    private volatile long maxResponseTime = 0;
    
    /**
     * Records a single request result.
     * 
     * Thread-safe and non-blocking.
     * 
     * @param success Whether the request succeeded
     * @param responseTimeMs Response time in milliseconds
     */
    public void recordRequest(boolean success, long responseTimeMs) {
        totalRequests.incrementAndGet();
        
        if (success) {
            successCount.incrementAndGet();
        } else {
            failureCount.incrementAndGet();
        }
        
        totalResponseTime.addAndGet(responseTimeMs);
        responseTimes.add(responseTimeMs);
        
        // Update min/max (small race condition possible, but acceptable for metrics)
        updateMinMax(responseTimeMs);
    }
    
    /**
     * Updates minimum and maximum response times
     */
    private void updateMinMax(long responseTimeMs) {
        // Update minimum
        long currentMin = minResponseTime;
        while (responseTimeMs < currentMin) {
            if (compareAndSetMin(currentMin, responseTimeMs)) {
                break;
            }
            currentMin = minResponseTime;
        }
        
        // Update maximum
        long currentMax = maxResponseTime;
        while (responseTimeMs > currentMax) {
            if (compareAndSetMax(currentMax, responseTimeMs)) {
                break;
            }
            currentMax = maxResponseTime;
        }
    }
    
    private synchronized boolean compareAndSetMin(long expected, long update) {
        if (minResponseTime == expected) {
            minResponseTime = update;
            return true;
        }
        return false;
    }
    
    private synchronized boolean compareAndSetMax(long expected, long update) {
        if (maxResponseTime == expected) {
            maxResponseTime = update;
            return true;
        }
        return false;
    }
    
    /**
     * Builds the final test result from collected metrics.
     * 
     * This should be called after all requests have been recorded.
     * 
     * @return RealTestResult containing aggregated metrics
     */
    public RealTestResult buildResult() {
        long total = totalRequests.get();
        long success = successCount.get();
        long failure = failureCount.get();
        long totalTime = totalResponseTime.get();
        
        long avgTime = total > 0 ? totalTime / total : 0;
        long minTime = minResponseTime == Long.MAX_VALUE ? 0 : minResponseTime;
        long maxTime = maxResponseTime;
        
        // Convert queue to list for result
        List<Long> responseTimesList = new ArrayList<>(responseTimes);
        
        log.info("Metrics collected - Total: {}, Success: {}, Failure: {}, Avg: {}ms", 
                 total, success, failure, avgTime);
        
        return RealTestResult.builder()
                .totalRequests(total)
                .successCount(success)
                .failureCount(failure)
                .avgResponseTime(avgTime)
                .minResponseTime(minTime)
                .maxResponseTime(maxTime)
                .responseTimes(responseTimesList)
                .build();
    }
    
    /**
     * Resets all metrics (useful for reusing the collector)
     */
    public void reset() {
        totalRequests.set(0);
        successCount.set(0);
        failureCount.set(0);
        totalResponseTime.set(0);
        responseTimes.clear();
        minResponseTime = Long.MAX_VALUE;
        maxResponseTime = 0;
    }
    
    /**
     * Gets current statistics (non-blocking snapshot)
     */
    public String getSnapshot() {
        return String.format("Requests: %d, Success: %d, Failure: %d, Avg: %dms",
                totalRequests.get(), successCount.get(), failureCount.get(),
                totalRequests.get() > 0 ? totalResponseTime.get() / totalRequests.get() : 0);
    }
}
