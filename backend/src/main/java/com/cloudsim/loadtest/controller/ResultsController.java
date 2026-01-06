package com.cloudsim.loadtest.controller;

import com.cloudsim.loadtest.dto.TestResultResponse;
import com.cloudsim.loadtest.entity.RequestMetric;
import com.cloudsim.loadtest.entity.TestRun;
import com.cloudsim.loadtest.repository.RequestMetricRepository;
import com.cloudsim.loadtest.repository.TestRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Results Controller - Handles test result retrieval
 * Secured endpoints - requires authentication
 */
@RestController
@RequestMapping("/results")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://localhost:5174"})
public class ResultsController {
    
    private final TestRunRepository testRunRepository;
    private final RequestMetricRepository requestMetricRepository;
    
    /**
     * Get test result details by test ID
     * GET /results/{testId}
     * Returns aggregated metrics and detailed request metrics
     */
    @GetMapping("/{testId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER', 'VIEWER')")
    public ResponseEntity<?> getTestResults(@PathVariable Long testId) {
        try {
            TestRun testRun = testRunRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Test run not found"));
            
            List<RequestMetric> metrics = requestMetricRepository
                    .findByTestRunIdOrderByTimestampAsc(testId);
            
            log.info("Retrieved test results - Test ID: {}, Metrics count: {}", testId, metrics != null ? metrics.size() : 0);
            
            // Convert TestRun entity and metrics to DTO
            TestResultResponse response = convertToResultResponse(testRun, metrics);
            
            log.info("Final response - CPU: {}%, Memory: {}%", 
                    response.getAvgCpuUtilization(), response.getAvgMemoryUtilization());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to retrieve test results for test: {}", testId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Test results not found"));
        }
    }
    
    /**
     * Convert TestRun entity and metrics to TestResultResponse DTO
     */
    private TestResultResponse convertToResultResponse(TestRun testRun, List<RequestMetric> metrics) {
        TestResultResponse.TestResultResponseBuilder builder = TestResultResponse.builder()
                .id(testRun.getId())
                .testRunId(testRun.getId())
                .totalRequests(testRun.getTotalRequests() != null ? testRun.getTotalRequests().longValue() : 0L)
                .successfulRequests(testRun.getSuccessfulRequests() != null ? testRun.getSuccessfulRequests().longValue() : 0L)
                .failedRequests(testRun.getFailedRequests() != null ? testRun.getFailedRequests().longValue() : 0L)
                .avgResponseTime(testRun.getAverageResponseTime() != null ? testRun.getAverageResponseTime() : 0.0)
                .minResponseTime(testRun.getMinResponseTime() != null ? testRun.getMinResponseTime().doubleValue() : 0.0)
                .maxResponseTime(testRun.getMaxResponseTime() != null ? testRun.getMaxResponseTime().doubleValue() : 0.0)
                .actualRps(testRun.getThroughput() != null ? testRun.getThroughput() : 0.0)
                .errorMessage(testRun.getErrorMessage());
        
        // Calculate success rate
        long total = testRun.getTotalRequests() != null ? testRun.getTotalRequests() : 0;
        long successful = testRun.getSuccessfulRequests() != null ? testRun.getSuccessfulRequests() : 0;
        double successRate = total > 0 ? (successful * 100.0 / total) : 0.0;
        builder.successRate(successRate);
        
        // Calculate CPU and memory utilization (simulated based on load)
        // This should ALWAYS be calculated based on testRun data, not metrics
        log.debug("TestRun for utilization calc - ID: {}, CPU Cores: {}, RPS: {}, Memory: {}", 
                testRun.getId(), testRun.getVmCpuCores(), testRun.getRequestsPerSecond(), testRun.getVmMemoryMB());
        
        double avgCpu = calculateAvgCpuUtilization(testRun);
        double peakCpu = Math.min(100.0, avgCpu * 1.3);
        double avgMemory = calculateAvgMemoryUtilization(testRun);
        double peakMemory = Math.min(100.0, avgMemory * 1.2);
        
        log.debug("Calculated utilization - Avg CPU: {}%, Peak CPU: {}%, Avg Memory: {}%, Peak Memory: {}%", 
                avgCpu, peakCpu, avgMemory, peakMemory);
        
        builder.avgCpuUtilization(avgCpu)
               .peakCpuUtilization(peakCpu)
               .avgMemoryUtilization(avgMemory)
               .peakMemoryUtilization(peakMemory);
        
        // Calculate percentiles from metrics
        if (metrics != null && !metrics.isEmpty()) {
            List<Long> responseTimes = metrics.stream()
                    .map(RequestMetric::getResponseTime)
                    .sorted()
                    .toList();
            
            int size = responseTimes.size();
            if (size > 0) {
                // Median (P50)
                double median = size % 2 == 0 
                    ? (responseTimes.get(size / 2 - 1) + responseTimes.get(size / 2)) / 2.0
                    : responseTimes.get(size / 2);
                builder.medianResponseTime(median);
                
                // P95
                int p95Index = (int) Math.ceil(0.95 * size) - 1;
                builder.p95ResponseTime(responseTimes.get(Math.max(0, p95Index)).doubleValue());
                
                // P99
                int p99Index = (int) Math.ceil(0.99 * size) - 1;
                builder.p99ResponseTime(responseTimes.get(Math.max(0, p99Index)).doubleValue());
            }
        } else {
            // No metrics - use testRun averages for percentiles
            builder.medianResponseTime(testRun.getAverageResponseTime() != null ? testRun.getAverageResponseTime() : 0.0)
                   .p95ResponseTime(testRun.getMaxResponseTime() != null ? testRun.getMaxResponseTime().doubleValue() : 0.0)
                   .p99ResponseTime(testRun.getMaxResponseTime() != null ? testRun.getMaxResponseTime().doubleValue() : 0.0);
        }
        
        return builder.build();
    }
    
    /**
     * Calculate average CPU utilization based on load factor
     */
    private double calculateAvgCpuUtilization(TestRun testRun) {
        if (testRun.getVmCpuCores() == null || testRun.getRequestsPerSecond() == null) {
            return 0.0;
        }
        
        int maxCapacity = testRun.getVmCpuCores() * 250; // Each core ~250 RPS
        double loadFactor = (double) testRun.getRequestsPerSecond() / maxCapacity;
        
        // CPU usage increases with load
        double cpuUsage = Math.min(95.0, loadFactor * 70.0);
        return Math.max(5.0, cpuUsage); // Minimum 5% overhead
    }
    
    /**
     * Calculate average memory utilization based on VM specs
     */
    private double calculateAvgMemoryUtilization(TestRun testRun) {
        if (testRun.getVmMemoryMB() == null || testRun.getRequestsPerSecond() == null) {
            return 0.0;
        }
        
        // Base memory usage
        double baseMemory = 20.0; // 20% base
        
        // Additional memory for concurrent requests
        int concurrentRequests = testRun.getRequestsPerSecond();
        double additionalMemory = Math.min(50.0, concurrentRequests / 10.0);
        
        return Math.min(90.0, baseMemory + additionalMemory);
    }
    
    /**
     * Error response wrapper
     */
    private record ErrorResponse(String message) {}
}
