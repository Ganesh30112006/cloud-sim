package com.cloudsim.loadtest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Test Result Response DTO - Detailed test metrics
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResultResponse {
    
    private Long id;
    private Long testRunId;
    
    // Request metrics
    private Long totalRequests;
    private Long successfulRequests;
    private Long failedRequests;
    private Double successRate;
    
    // Response time metrics (milliseconds)
    private Double avgResponseTime;
    private Double minResponseTime;
    private Double maxResponseTime;
    private Double medianResponseTime;
    private Double p95ResponseTime;
    private Double p99ResponseTime;
    
    // Throughput
    private Double actualRps;
    
    // VM Utilization (for simulation)
    private Double avgCpuUtilization;
    private Double avgMemoryUtilization;
    private Double peakCpuUtilization;
    private Double peakMemoryUtilization;
    
    private String errorMessage;
}
