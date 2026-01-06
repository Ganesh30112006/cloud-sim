package com.cloudsim.loadtest.service;

import com.cloudsim.loadtest.dto.TestRequest;
import com.cloudsim.loadtest.dto.TestResponse;
import com.cloudsim.loadtest.dto.TestRunResponse;
import com.cloudsim.loadtest.engine.LoadInjectionEngine;
import com.cloudsim.loadtest.realtime.RealTestConfig;
import com.cloudsim.loadtest.realtime.RealTestResult;
import com.cloudsim.loadtest.realtime.RealTimeLoadEngine;
import com.cloudsim.loadtest.entity.RequestMetric;
import com.cloudsim.loadtest.entity.TestRun;
import com.cloudsim.loadtest.entity.User;
import com.cloudsim.loadtest.repository.RequestMetricRepository;
import com.cloudsim.loadtest.repository.TestRunRepository;
import com.cloudsim.loadtest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Test Execution Service - Orchestrates load test execution
 * Validates requests, executes tests, and stores results
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TestService {
    
    private final TestRunRepository testRunRepository;
    private final RequestMetricRepository requestMetricRepository;
    private final UserRepository userRepository;
    
    // Initialize RealTimeLoadEngine for real-time testing
    private final RealTimeLoadEngine realTimeEngine = new RealTimeLoadEngine();
    
    @Value("${loadtest.max-rps}")
    private int maxRps;
    
    @Value("${loadtest.max-duration}")
    private int maxDuration;
    
    @Value("${loadtest.thread-pool-size}")
    private int threadPoolSize;
    
    @Value("${loadtest.request-timeout}")
    private int requestTimeout;
    
    @Value("#{'${loadtest.allowed-domains}'.split(',')}")
    private List<String> allowedDomains;
    
    /**
     * Execute load test asynchronously
     */
    @Transactional
    public TestResponse runTest(TestRequest request) {
        // Validate request
        validateTestRequest(request);
        
        // Get current user
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Create test run entity
        TestRun testRun = TestRun.builder()
                .user(user)
                .mode(request.getMode() != null ? TestRun.TestMode.valueOf(request.getMode()) : TestRun.TestMode.SIMULATION)
                .testType(TestRun.TestType.valueOf(request.getTestType()))
                .applicationUrl(request.getApplicationUrl())
                .requestsPerSecond(request.getRequestsPerSecond())
                .durationSeconds(request.getDurationSeconds())
                .stepValue(request.getStepValue())
                .vmCpuCores(request.getVmCpuCores())
                .vmMemoryMB(request.getVmMemoryMB())
                .status(TestRun.TestStatus.PENDING)
                .build();
        
        testRun = testRunRepository.save(testRun);
        
        // Execute test asynchronously
        final Long testRunId = testRun.getId();
        CompletableFuture.runAsync(() -> executeTestAsync(testRunId, request));
        
        log.info("Test queued: id={}, user={}, type={}", testRunId, username, request.getTestType());
        
        return TestResponse.builder()
                .id(testRunId)
                .status("PENDING")
                .message("Test execution started")
                .build();
    }
    
    /**
     * Execute test asynchronously in background
     */
    private void executeTestAsync(Long testRunId, TestRequest request) {
        TestRun testRun = testRunRepository.findById(testRunId)
                .orElseThrow(() -> new RuntimeException("Test run not found"));
        
        try {
            // Update status to RUNNING
            testRun.setStatus(TestRun.TestStatus.RUNNING);
            testRun.setStartedAt(LocalDateTime.now());
            testRunRepository.save(testRun);
            
            LoadInjectionEngine.LoadTestResult result;
            
            // Check mode: SIMULATION or REAL_TIME
            if (TestRun.TestMode.SIMULATION.equals(testRun.getMode())) {
                // SIMULATION MODE: Generate simulated results based on VM capacity
                result = executeSimulatedTest(request, testRun);
            } else {
                // REAL_TIME MODE: Execute actual load test with NEW RealTimeLoadEngine
                log.info("Executing REAL_TIME test with RealTimeLoadEngine");
                
                RealTestConfig config = RealTestConfig.builder()
                        .url(request.getApplicationUrl())
                        .testType(TestRun.TestType.valueOf(request.getTestType()))
                        .requestsPerSecond(request.getRequestsPerSecond())
                        .durationSeconds(request.getDurationSeconds())
                        .step(request.getStepValue() != null ? request.getStepValue() : 5)
                        .timeoutMs(requestTimeout)
                        .build();
                
                RealTestResult realResult = realTimeEngine.runTest(config);
                
                // Convert RealTestResult to LoadInjectionEngine.LoadTestResult format
                result = convertRealTestResult(realResult, request);
            }
            
            // Update test run with results
            testRun.setStatus(TestRun.TestStatus.COMPLETED);
            testRun.setCompletedAt(LocalDateTime.now());
            testRun.setTotalRequests(result.getTotalRequests());
            testRun.setSuccessfulRequests(result.getSuccessfulRequests());
            testRun.setFailedRequests(result.getFailedRequests());
            testRun.setAverageResponseTime(result.getAverageResponseTime());
            testRun.setMinResponseTime(result.getMinResponseTime());
            testRun.setMaxResponseTime(result.getMaxResponseTime());
            testRun.setThroughput(result.getThroughput());
            
            testRunRepository.save(testRun);
            
            // Save request metrics (sample if too many)
            final List<RequestMetric> allMetrics = result.getRequestMetrics();
            List<RequestMetric> metricsToSave = allMetrics;
            if (allMetrics.size() > 10000) {
                // Sample every Nth metric to keep storage manageable
                int sampleRate = allMetrics.size() / 10000;
                metricsToSave = allMetrics.stream()
                        .filter(m -> allMetrics.indexOf(m) % sampleRate == 0)
                        .toList();
            }
            
            for (RequestMetric metric : metricsToSave) {
                metric.setTestRun(testRun);
            }
            requestMetricRepository.saveAll(metricsToSave);
            
            log.info("Test completed: id={}, total={}, success={}, failed={}", 
                    testRunId, result.getTotalRequests(), 
                    result.getSuccessfulRequests(), result.getFailedRequests());
            
        } catch (Exception e) {
            log.error("Test execution failed: id=" + testRunId, e);
            testRun.setStatus(TestRun.TestStatus.FAILED);
            testRun.setCompletedAt(LocalDateTime.now());
            testRun.setErrorMessage(e.getMessage());
            testRunRepository.save(testRun);
        }
    }
    
    /**
     * Convert RealTestResult to LoadInjectionEngine.LoadTestResult
     */
    private LoadInjectionEngine.LoadTestResult convertRealTestResult(RealTestResult realResult, TestRequest request) {
        List<RequestMetric> metrics = new ArrayList<>();
        
        // Create sample metrics from response times
        List<Long> responseTimes = realResult.getResponseTimes();
        long timestamp = System.currentTimeMillis();
        
        for (int i = 0; i < Math.min(responseTimes.size(), 10000); i++) {
            RequestMetric metric = new RequestMetric();
            metric.setTimestamp(LocalDateTime.now().plusNanos(i * 1000000L));
            metric.setResponseTime(responseTimes.get(i));
            metric.setSuccess(i < realResult.getSuccessCount());
            metric.setStatusCode(i < realResult.getSuccessCount() ? 200 : 500);
            metric.setCurrentRps(request.getRequestsPerSecond());
            metrics.add(metric);
        }
        
        return LoadInjectionEngine.LoadTestResult.builder()
                .totalRequests(realResult.getTotalRequests())
                .successfulRequests((int) realResult.getSuccessCount())
                .failedRequests((int) realResult.getFailureCount())
                .averageResponseTime(realResult.getAvgResponseTime())
                .minResponseTime(realResult.getMinResponseTime())
                .maxResponseTime(realResult.getMaxResponseTime())
                .throughput((double) request.getRequestsPerSecond())
                .requestMetrics(metrics)
                .build();
    }
    
    /**
     * Execute simulated test based on VM capacity and configuration
     * No actual HTTP requests are made
     */
    private LoadInjectionEngine.LoadTestResult executeSimulatedTest(TestRequest request, TestRun testRun) {
        int rps = request.getRequestsPerSecond();
        int duration = request.getDurationSeconds();
        int vmCores = request.getVmCpuCores();
        int vmMemory = request.getVmMemoryMB();
        String testType = request.getTestType();
        Integer stepValue = request.getStepValue();
        
        // Calculate total requests based on test type
        int totalRequests;
        double avgRps; // Average RPS throughout the test
        
        if ("STRESS".equals(testType) && stepValue != null && stepValue > 0) {
            // STRESS test: RPS increases by stepValue every second
            // Example: Start RPS=10, step=5, duration=5s
            // Second 1: 10 RPS
            // Second 2: 15 RPS  
            // Second 3: 20 RPS
            // Second 4: 25 RPS
            // Second 5: 30 RPS
            // Total = 10 + 15 + 20 + 25 + 30 = 100 requests
            totalRequests = 0;
            int currentRps = rps;
            for (int i = 0; i < duration; i++) {
                totalRequests += currentRps;
                currentRps += stepValue;
            }
            // Calculate average RPS for capacity calculations
            int finalRps = rps + (stepValue * (duration - 1));
            avgRps = (rps + finalRps) / 2.0;
            
        } else if ("SPIKE".equals(testType) && stepValue != null && stepValue > 0) {
            // SPIKE test: High load for first portion, then normal
            // Example: duration=10s, spike lasts 30% of time
            int spikeDuration = Math.max(1, duration / 3);
            int normalDuration = duration - spikeDuration;
            int spikeRps = rps * 5; // 5x normal load during spike
            totalRequests = (spikeRps * spikeDuration) + (rps * normalDuration);
            avgRps = (spikeRps + rps) / 2.0;
            
        } else {
            // LOAD test: Constant RPS
            totalRequests = rps * duration;
            avgRps = rps;
        }
        
        // Calculate success rate based on VM capacity with more variation
        // Formula: Success rate decreases if load exceeds VM capacity
        int maxCapacity = vmCores * 250; // Each core can handle ~250 RPS
        double loadFactor = avgRps / maxCapacity;
        
        // More dynamic success rate calculation
        double successRate;
        if (loadFactor <= 0.5) {
            // Under 50% capacity: 95-99% success
            successRate = 0.95 + (Math.random() * 0.04);
        } else if (loadFactor <= 0.8) {
            // 50-80% capacity: 90-95% success
            successRate = 0.90 + (Math.random() * 0.05);
        } else if (loadFactor <= 1.0) {
            // 80-100% capacity: 85-92% success
            successRate = 0.85 + (Math.random() * 0.07);
        } else if (loadFactor <= 1.5) {
            // 100-150% over capacity: 70-85% success
            successRate = 0.70 + (Math.random() * 0.15);
        } else {
            // > 150% over capacity: 50-70% success
            successRate = 0.50 + (Math.random() * 0.20);
        }
        successRate = Math.max(0.50, Math.min(0.99, successRate)); // Between 50% and 99%
        
        int successfulRequests = (int) (totalRequests * successRate);
        int failedRequests = totalRequests - successfulRequests;
        
        // Simulate response times based on load
        // Base response time increases with load factor
        double baseResponseTime = 20.0 + (loadFactor * 30.0); // 20-50ms base
        double minResponseTime = baseResponseTime * 0.3;
        double maxResponseTime = baseResponseTime * 5.0;
        double avgResponseTime = baseResponseTime;
        
        // Calculate throughput (actual RPS achieved)
        double throughput = loadFactor > 1.2 ? avgRps * 0.8 : avgRps * 0.95; // Slight degradation under heavy load
        
        // Generate sample metrics with varying RPS for STRESS tests
        List<RequestMetric> metrics = new ArrayList<>();
        int sampleSize = Math.min(1000, totalRequests / 10); // Sample 10% up to 1000 metrics
        
        for (int i = 0; i < sampleSize; i++) {
            // Calculate current RPS for this sample (important for STRESS tests)
            int currentRps;
            if ("STRESS".equals(testType) && stepValue != null && stepValue > 0) {
                // For STRESS tests, RPS increases over time
                double timeProgress = (double) i / sampleSize; // 0.0 to 1.0
                int timeInSeconds = (int) (timeProgress * duration);
                currentRps = rps + (stepValue * timeInSeconds);
            } else if ("SPIKE".equals(testType)) {
                // For SPIKE tests, high RPS at start then drops
                double timeProgress = (double) i / sampleSize;
                currentRps = timeProgress < 0.33 ? (rps * 5) : rps;
            } else {
                // For LOAD tests, constant RPS
                currentRps = rps;
            }
            
            // Vary response time around average
            double variance = (Math.random() - 0.5) * baseResponseTime;
            long responseTime = (long) Math.max(minResponseTime, Math.min(maxResponseTime, avgResponseTime + variance));
            boolean success = Math.random() < successRate;
            
            RequestMetric metric = RequestMetric.builder()
                    .timestamp(LocalDateTime.now().plusSeconds(i * duration / sampleSize))
                    .responseTime(responseTime)
                    .statusCode(success ? 200 : 500)
                    .success(success)
                    .currentRps(currentRps)
                    .errorMessage(success ? null : "Simulated load exceeded capacity")
                    .build();
            
            metrics.add(metric);
        }
        
        // Build and return result
        return LoadInjectionEngine.LoadTestResult.builder()
                .totalRequests(totalRequests)
                .successfulRequests(successfulRequests)
                .failedRequests(failedRequests)
                .averageResponseTime(avgResponseTime)
                .minResponseTime((long) minResponseTime)
                .maxResponseTime((long) maxResponseTime)
                .throughput(throughput)
                .requestMetrics(metrics)
                .build();
    }
    
    /**
     * Validate test request parameters
     */
    private void validateTestRequest(TestRequest request) {
        // Validate RPS
        if (request.getRequestsPerSecond() <= 0 || request.getRequestsPerSecond() > maxRps) {
            throw new IllegalArgumentException(
                    "Requests per second must be between 1 and " + maxRps);
        }
        
        // Validate duration
        if (request.getDurationSeconds() <= 0 || request.getDurationSeconds() > maxDuration) {
            throw new IllegalArgumentException(
                    "Duration must be between 1 and " + maxDuration + " seconds");
        }
        
        // Validate VM configuration only for SIMULATION mode
        if ("SIMULATION".equals(request.getMode()) || request.getMode() == null) {
            if (request.getVmCpuCores() == null || request.getVmCpuCores() < 1) {
                throw new IllegalArgumentException("VM CPU cores must be at least 1 for SIMULATION mode");
            }
            if (request.getVmMemoryMB() == null || request.getVmMemoryMB() < 512) {
                throw new IllegalArgumentException("VM memory must be at least 512 MB for SIMULATION mode");
            }
        } else {
            // For REAL_TIME mode, set default VM values if not provided (for metrics compatibility)
            if (request.getVmCpuCores() == null) {
                request.setVmCpuCores(4); // Default
            }
            if (request.getVmMemoryMB() == null) {
                request.setVmMemoryMB(4096); // Default
            }
        }
        
        // Validate URL only for REAL_TIME mode
        if ("REAL_TIME".equals(request.getMode())) {
            if (request.getApplicationUrl() == null || request.getApplicationUrl().isEmpty()) {
                throw new IllegalArgumentException("Application URL is required for REAL_TIME mode");
            }
            
            try {
                URI uri = URI.create(request.getApplicationUrl());
                String host = uri.getHost();
                
                boolean allowed = allowedDomains.stream()
                        .anyMatch(domain -> host != null && 
                                (host.equals(domain) || host.endsWith("." + domain)));
                
                if (!allowed) {
                    throw new IllegalArgumentException(
                            "Domain not allowed. Allowed domains: " + String.join(", ", allowedDomains));
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid URL: " + e.getMessage());
            }
        } else {
            // For SIMULATION mode, set a default URL if not provided
            if (request.getApplicationUrl() == null || request.getApplicationUrl().isEmpty()) {
                request.setApplicationUrl("http://localhost:8081/simulation");
            }
        }
    }
    
    /**
     * Get user's test runs
     */
    @Transactional(readOnly = true)
    public List<TestRunResponse> getMyTests() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return testRunRepository.findByUserIdOrderByStartedAtDesc(user.getId()).stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * Get all test runs (ADMIN only)
     */
    @Transactional(readOnly = true)
    public List<TestRunResponse> getAllTests() {
        return testRunRepository.findAllByOrderByStartedAtDesc().stream()
                .map(this::convertToResponse)
                .toList();
    }
    
    /**
     * Get test run by ID
     */
    @Transactional(readOnly = true)
    public TestRunResponse getTestById(Long id) {
        TestRun testRun = testRunRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test run not found"));
        return convertToResponse(testRun);
    }
    
    /**
     * Convert TestRun entity to TestRunResponse DTO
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
}
