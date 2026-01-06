package com.cloudsim.loadtest.realtime;

import com.cloudsim.loadtest.entity.TestRun.TestType;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Main engine for executing real-time load tests.
 * 
 * This is the primary entry point for the real-time testing system.
 * It orchestrates HTTP execution, rate limiting, and metrics collection.
 * 
 * Usage:
 * <pre>
 * RealTimeLoadEngine engine = new RealTimeLoadEngine();
 * RealTestResult result = engine.runTest(config);
 * System.out.println("Avg Response Time: " + result.getAvgResponseTime() + "ms");
 * </pre>
 * 
 * WARNING: This engine sends REAL HTTP traffic to the configured URL.
 * Ensure you have permission to test the target system and that it can handle the load.
 */
@Slf4j
public class RealTimeLoadEngine {
    
    // Safety limit: Maximum RPS to prevent accidental DDoS
    private static final int MAX_RPS_LIMIT = 1000;
    
    /**
     * Executes a real-time load test based on the provided configuration.
     * 
     * WARNING: This sends real traffic to the target URL.
     * 
     * @param config Test configuration (URL, type, RPS, duration, etc.)
     * @return RealTestResult containing aggregated metrics
     * @throws IllegalArgumentException if config is invalid
     * @throws RuntimeException if test execution fails
     */
    public RealTestResult runTest(RealTestConfig config) {
        // Validate configuration
        config.validate();
        
        log.info("========================================");
        log.info("Starting REAL-TIME Load Test");
        log.info("URL: {}", config.getUrl());
        log.info("Type: {}", config.getTestType());
        log.info("RPS: {}", config.getRequestsPerSecond());
        log.info("Duration: {}s", config.getDurationSeconds());
        log.info("Timeout: {}ms", config.getTimeoutMs());
        log.info("========================================");
        
        // Initialize components
        HttpRequestExecutor executor = new HttpRequestExecutor(config.getUrl(), config.getTimeoutMs());
        RealMetricsCollector metrics = new RealMetricsCollector();
        RateLimiter rateLimiter = new RateLimiter(MAX_RPS_LIMIT);
        
        try {
            // Create task that executes a single request
            Runnable requestTask = () -> {
                HttpRequestExecutor.RequestResult result = executor.executeRequest();
                metrics.recordRequest(result.success, result.responseTimeMs);
            };
            
            // Schedule requests based on test type
            CountDownLatch completionLatch = scheduleRequests(
                    config, 
                    rateLimiter, 
                    requestTask
            );
            
            // Wait for all requests to complete (with timeout)
            long maxWaitTime = (config.getDurationSeconds() + 10) * 1000L; // Duration + 10s buffer
            boolean completed = completionLatch.await(maxWaitTime, TimeUnit.MILLISECONDS);
            
            if (!completed) {
                log.warn("Test did not complete within expected time. Some requests may still be pending.");
            }
            
            // Build final result
            RealTestResult result = metrics.buildResult();
            
            log.info("========================================");
            log.info("Test Completed");
            log.info("Total Requests: {}", result.getTotalRequests());
            log.info("Success: {} ({:.2f}%)", result.getSuccessCount(), result.getSuccessRate());
            log.info("Failures: {}", result.getFailureCount());
            log.info("Avg Response Time: {}ms", result.getAvgResponseTime());
            log.info("Min Response Time: {}ms", result.getMinResponseTime());
            log.info("Max Response Time: {}ms", result.getMaxResponseTime());
            log.info("P50: {}ms, P95: {}ms, P99: {}ms", 
                     result.getMedianResponseTime(),
                     result.getP95ResponseTime(),
                     result.getP99ResponseTime());
            log.info("========================================");
            
            return result;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Test interrupted", e);
            throw new RuntimeException("Test execution interrupted", e);
        } catch (Exception e) {
            log.error("Test execution failed", e);
            throw new RuntimeException("Test execution failed: " + e.getMessage(), e);
        } finally {
            // Clean up resources
            executor.shutdown();
            rateLimiter.shutdown();
        }
    }
    
    /**
     * Schedules requests based on test type
     */
    private CountDownLatch scheduleRequests(RealTestConfig config, 
                                           RateLimiter rateLimiter, 
                                           Runnable requestTask) {
        TestType testType = config.getTestType();
        
        switch (testType) {
            case LOAD:
                // Constant RPS for full duration
                return rateLimiter.scheduleAtRate(
                        config.getRequestsPerSecond(),
                        config.getDurationSeconds(),
                        requestTask
                );
                
            case STRESS:
                // Gradually increasing RPS
                return rateLimiter.scheduleWithIncreasingRate(
                        config.getRequestsPerSecond(),
                        config.getStep(),
                        config.getDurationSeconds(),
                        requestTask
                );
                
            case SPIKE:
                // Sudden burst pattern
                return rateLimiter.scheduleWithSpikePattern(
                        config.getRequestsPerSecond(),
                        config.getDurationSeconds(),
                        requestTask
                );
                
            default:
                throw new IllegalArgumentException("Unsupported test type: " + testType);
        }
    }
    
    /**
     * Quick test method for debugging/validation
     * 
     * @param url URL to test
     * @param rps Requests per second
     * @param durationSeconds Test duration
     * @return Test result
     */
    public RealTestResult quickTest(String url, int rps, int durationSeconds) {
        RealTestConfig config = RealTestConfig.builder()
                .url(url)
                .testType(TestType.LOAD)
                .requestsPerSecond(rps)
                .durationSeconds(durationSeconds)
                .timeoutMs(5000)
                .build();
        
        return runTest(config);
    }
}
