package com.cloudsim.loadtest.service;

import com.cloudsim.loadtest.dto.*;
import com.cloudsim.loadtest.engine.LoadTestResult;
import com.cloudsim.loadtest.engine.RequestExecutionResult;
import com.cloudsim.loadtest.entity.*;
import com.cloudsim.loadtest.realtime.RealTestConfig;
import com.cloudsim.loadtest.realtime.RealTestResult;
import com.cloudsim.loadtest.realtime.RealTimeLoadEngine;
import com.cloudsim.loadtest.repository.*;
import com.cloudsim.loadtest.security.UserPrincipal;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Test Execution Service
 * 
 * Orchestrates load test execution (simulation and real-time modes)
 * Handles database persistence and result aggregation
 */
@Service
public class LoadTestService {
    
    private static final Logger logger = LoggerFactory.getLogger(LoadTestService.class);
    
    @Autowired
    private TestRunRepository testRunRepository;
    
    @Autowired
    private TestResultRepository testResultRepository;
    
    @Autowired
    private RequestMetricRepository requestMetricRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final RealTimeLoadEngine realTimeEngine;
    
    public LoadTestService() {
        this.realTimeEngine = new RealTimeLoadEngine();
    }
    
    /**
     * Execute load test (both simulation and real-time)
     */
    @Transactional
    public TestRunResponse executeTest(TestRunRequest request) {
        // Get current user
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate request
        validateTestRequest(request);
        
        // Create test run entity
        TestRun testRun = TestRun.builder()
                .user(user)
                .mode(request.getMode())
                .testType(request.getTestType())
                .applicationUrl(request.getApplicationUrl())
                .requestsPerSecond(request.getRequestsPerSecond())
                .durationSeconds(request.getDurationSeconds())
                .stepValue(request.getStepValue())
                .vmCpuCores(request.getVmCpuCores())
                .vmMemoryMB(request.getVmMemoryMB())
                .status(TestRun.TestStatus.RUNNING)
                .startedAt(LocalDateTime.now())
                .build();
        
        testRun = testRunRepository.save(testRun);
        
        // Execute test asynchronously
        final Long testRunId = testRun.getId();
        executeTestAsync(testRunId, request);
        
        return convertToResponse(testRun);
    }
    
    /**
     * Async test execution to avoid blocking API response
     */
    @Async
    @Transactional
    public void executeTestAsync(Long testRunId, TestRunRequest request) {
        TestRun testRun = testRunRepository.findById(testRunId)
                .orElseThrow(() -> new RuntimeException("Test run not found"));
        
        try {
            LoadTestResult result;
            
            if (request.getMode() == TestRun.TestMode.SIMULATION) {
                // Execute simulation - create simulated result
                int totalReqs = request.getRequestsPerSecond() * request.getDurationSeconds();
                int successReqs = (int) (totalReqs * 0.95); // 95% success rate
                result = LoadTestResult.builder()
                        .totalRequests(totalReqs)
                        .successfulRequests(successReqs)
                        .failedRequests(totalReqs - successReqs)
                        .avgResponseTime(50.0) // 50ms simulated average
                        .minResponseTime(10L)
                        .maxResponseTime(200L)
                        .actualRps((double) request.getRequestsPerSecond())
                        .build();
            } else {
                // Execute real-time load test using new engine
                RealTestConfig config = RealTestConfig.builder()
                        .url(request.getApplicationUrl())
                        .testType(request.getTestType())
                        .requestsPerSecond(request.getRequestsPerSecond())
                        .durationSeconds(request.getDurationSeconds())
                        .step(request.getStepValue() != null ? request.getStepValue() : 5)
                        .timeoutMs(5000) // 5 second timeout
                        .build();
                
                logger.info("Executing real-time test with config: {}", config);
                RealTestResult realResult = realTimeEngine.runTest(config);
                
                // Convert RealTestResult to LoadTestResult
                result = convertRealTestResult(realResult, request);
            }
            
            // Save results
            saveTestResults(testRun, result);
            
            // Update test run status
            testRun.setStatus(TestRun.TestStatus.COMPLETED);
            testRun.setCompletedAt(LocalDateTime.now());
            testRun.setTotalRequests(result.getTotalRequests());
            testRun.setSuccessfulRequests(result.getSuccessfulRequests());
            testRun.setFailedRequests(result.getFailedRequests());
            testRun.setAverageResponseTime(result.getAvgResponseTime());
            testRun.setThroughput(result.getActualRps());
            
            testRunRepository.save(testRun);
            
            logger.info("Test execution completed successfully: testRunId={}", testRunId);
            
        } catch (Exception e) {
            logger.error("Test execution failed: testRunId={}", testRunId, e);
            
            testRun.setStatus(TestRun.TestStatus.FAILED);
            testRun.setCompletedAt(LocalDateTime.now());
            testRun.setErrorMessage(e.getMessage());
            testRunRepository.save(testRun);
        }
    }
    
    /**
     * Save test results and metrics to database
     */
    private void saveTestResults(TestRun testRun, LoadTestResult result) {
        // Create TestResult entity
        TestResult testResult = TestResult.builder()
                .testRun(testRun)
                .totalRequests(result.getTotalRequests())
                .successfulRequests(result.getSuccessfulRequests())
                .failedRequests(result.getFailedRequests())
                .avgResponseTime(result.getAvgResponseTime())
                .minResponseTime(result.getMinResponseTime())
                .maxResponseTime(result.getMaxResponseTime())
                .medianResponseTime(result.getMedianResponseTime())
                .p95ResponseTime(result.getP95ResponseTime())
                .p99ResponseTime(result.getP99ResponseTime())
                .actualRps(result.getActualRps())
                .avgCpuUtilization(result.getAvgCpuUtilization())
                .avgMemoryUtilization(result.getAvgMemoryUtilization())
                .peakCpuUtilization(result.getPeakCpuUtilization())
                .peakMemoryUtilization(result.getPeakMemoryUtilization())
                .errorMessage(result.getErrorMessage())
                .build();
        
        testResultRepository.save(testResult);
        
        // Save individual request metrics (sample for large tests)
        List<RequestMetric> metrics = result.getRequestMetrics().stream()
                .limit(10000) // Limit to 10k metrics for performance
                .map(reqResult -> convertToRequestMetric(reqResult, testRun))
                .collect(Collectors.toList());
        
        if (!metrics.isEmpty()) {
            requestMetricRepository.saveAll(metrics);
        }
    }
    
    /**
     * Convert request execution result to entity
     */
    private RequestMetric convertToRequestMetric(RequestExecutionResult reqResult, TestRun testRun) {
        return RequestMetric.builder()
                .testRun(testRun)
                .timestamp(LocalDateTime.now().plusNanos(reqResult.getTimestamp() * 1000000))
                .responseTime(reqResult.getResponseTimeMs())
                .statusCode(reqResult.getStatusCode())
                .success(reqResult.isSuccess())
                .errorMessage(reqResult.getErrorMessage())
                .currentRps(reqResult.getCurrentRps())
                .build();
    }
    
    /**
     * Get user's own test runs
     */
    @Transactional(readOnly = true)
    public List<TestRunResponse> getUserTests() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        
        List<TestRun> testRuns = testRunRepository.findByUserIdOrderByStartedAtDesc(userPrincipal.getId());
        return testRuns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all test runs (ADMIN only)
     */
    @Transactional(readOnly = true)
    public List<TestRunResponse> getAllTests() {
        List<TestRun> testRuns = testRunRepository.findAllByOrderByStartedAtDesc();
        return testRuns.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get test result details
     */
    @Transactional(readOnly = true)
    public TestResultResponse getTestResult(Long testRunId) {
        TestResult result = testResultRepository.findByTestRunId(testRunId)
                .orElseThrow(() -> new RuntimeException("Test result not found"));
        
        return convertToResultResponse(result);
    }
    
    /**
     * Convert RealTestResult to LoadTestResult
     */
    private LoadTestResult convertRealTestResult(RealTestResult realResult, TestRunRequest request) {
        // Calculate actual RPS
        double actualRps = request.getDurationSeconds() > 0 
            ? (double) realResult.getTotalRequests() / request.getDurationSeconds() 
            : 0.0;
        
        // Create empty request metrics list (actual metrics are in realResult.getResponseTimes())
        List<RequestExecutionResult> requestMetrics = new ArrayList<>();
        
        // Optionally convert response times to RequestExecutionResult for storage
        for (int i = 0; i < Math.min(realResult.getResponseTimes().size(), 1000); i++) {
            Long responseTime = realResult.getResponseTimes().get(i);
            RequestExecutionResult metric = RequestExecutionResult.builder()
                    .timestamp(System.currentTimeMillis())
                    .responseTimeMs(responseTime)
                    .statusCode(200) // Assume success if in response times
                    .success(true)
                    .currentRps(request.getRequestsPerSecond())
                    .build();
            requestMetrics.add(metric);
        }
        
        return LoadTestResult.builder()
                .totalRequests((int) realResult.getTotalRequests())
                .successfulRequests((int) realResult.getSuccessCount())
                .failedRequests((int) realResult.getFailureCount())
                .avgResponseTime((double) realResult.getAvgResponseTime())
                .minResponseTime(realResult.getMinResponseTime())
                .maxResponseTime(realResult.getMaxResponseTime())
                .medianResponseTime(realResult.getMedianResponseTime())
                .p95ResponseTime(realResult.getP95ResponseTime())
                .p99ResponseTime(realResult.getP99ResponseTime())
                .actualRps(actualRps)
                .avgCpuUtilization(0.0) // Real-time mode doesn't track VM metrics
                .avgMemoryUtilization(0.0)
                .peakCpuUtilization(0.0)
                .peakMemoryUtilization(0.0)
                .requestMetrics(requestMetrics)
                .build();
    }
    
    /**
     * Validate test request
     */
    private void validateTestRequest(TestRunRequest request) {
        if (request.getMode() == TestRun.TestMode.REAL_TIME) {
            if (request.getApplicationUrl() == null || request.getApplicationUrl().isEmpty()) {
                throw new IllegalArgumentException("Application URL is required for real-time mode");
            }
            
            if (!request.getApplicationUrl().startsWith("http://") &&
                !request.getApplicationUrl().startsWith("https://")) {
                throw new IllegalArgumentException("Application URL must start with http:// or https://");
            }
        }
    }
    
    /**
     * Convert TestRun entity to response DTO
     */
    private TestRunResponse convertToResponse(TestRun testRun) {
        return TestRunResponse.builder()
                .id(testRun.getId())
                .username(testRun.getUser().getUsername())
                .mode(testRun.getMode())
                .testType(testRun.getTestType())
                .applicationUrl(testRun.getApplicationUrl())
                .requestsPerSecond(testRun.getRequestsPerSecond())
                .durationSeconds(testRun.getDurationSeconds())
                .stepValue(testRun.getStepValue())
                .vmCpuCores(testRun.getVmCpuCores())
                .vmMemoryMB(testRun.getVmMemoryMB())
                .status(testRun.getStatus())
                .startedAt(testRun.getStartedAt())
                .completedAt(testRun.getCompletedAt())
                .totalRequests(testRun.getTotalRequests())
                .successfulRequests(testRun.getSuccessfulRequests())
                .failedRequests(testRun.getFailedRequests())
                .averageResponseTime(testRun.getAverageResponseTime())
                .throughput(testRun.getThroughput())
                .errorMessage(testRun.getErrorMessage())
                .build();
    }
    
    /**
     * Convert TestResult entity to response DTO
     */
    private TestResultResponse convertToResultResponse(TestResult result) {
        double successRate = result.getTotalRequests() > 0 ?
                (result.getSuccessfulRequests() * 100.0 / result.getTotalRequests()) : 0.0;
        
        return TestResultResponse.builder()
                .id(result.getId())
                .testRunId(result.getTestRun().getId())
                .totalRequests(result.getTotalRequests())
                .successfulRequests(result.getSuccessfulRequests())
                .failedRequests(result.getFailedRequests())
                .successRate(successRate)
                .avgResponseTime(result.getAvgResponseTime())
                .minResponseTime(result.getMinResponseTime())
                .maxResponseTime(result.getMaxResponseTime())
                .medianResponseTime(result.getMedianResponseTime())
                .p95ResponseTime(result.getP95ResponseTime())
                .p99ResponseTime(result.getP99ResponseTime())
                .actualRps(result.getActualRps())
                .avgCpuUtilization(result.getAvgCpuUtilization())
                .avgMemoryUtilization(result.getAvgMemoryUtilization())
                .peakCpuUtilization(result.getPeakCpuUtilization())
                .peakMemoryUtilization(result.getPeakMemoryUtilization())
                .errorMessage(result.getErrorMessage())
                .build();
    }
}
