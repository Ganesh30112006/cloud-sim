package com.cloudsim.loadtest.engine;

import com.cloudsim.loadtest.entity.TestRun;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Load Test Result - Aggregates all metrics from a load test execution
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoadTestResult {
    
    private Long testRunId;
    private TestRun.TestMode mode;
    private TestRun.TestType testType;
    
    // Request counts
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;
    
    // Response time metrics (milliseconds)
    private double avgResponseTime;
    private double minResponseTime;
    private double maxResponseTime;
    private double medianResponseTime;
    private double p95ResponseTime;
    private double p99ResponseTime;
    
    // Throughput
    private double actualRps;
    
    // VM Utilization (for simulation mode)
    private double avgCpuUtilization;
    private double avgMemoryUtilization;
    private double peakCpuUtilization;
    private double peakMemoryUtilization;
    
    // Individual request metrics
    @Builder.Default
    private List<RequestExecutionResult> requestMetrics = new ArrayList<>();
    
    // Error details
    private String errorMessage;
    
    // Test duration
    private long durationMs;
}
