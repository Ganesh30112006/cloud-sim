package com.cloudsim.loadtest.engine;

import com.cloudsim.loadtest.entity.TestRun;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Real-Time Load Injection Engine
 * 
 * Executes ACTUAL HTTP requests to target URLs with controlled RPS
 * Supports LOAD, STRESS, and SPIKE test types
 */
@Component
public class RealTimeLoadEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(RealTimeLoadEngine.class);
    
    @Value("${loadtest.thread-pool-size:100}")
    private int threadPoolSize;
    
    @Value("${loadtest.request-timeout:30000}")
    private int requestTimeout;
    
    @Value("${loadtest.max-rps:1000}")
    private int maxRps;
    
    private final HttpClient httpClient;
    
    public RealTimeLoadEngine() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }
    
    /**
     * Execute real-time load test with actual HTTP requests
     */
    public LoadTestResult executeLoadTest(
            String targetUrl,
            TestRun.TestType testType,
            int baseRps,
            int durationSeconds,
            int stepValue) {
        
        logger.info("Starting real-time load test: URL={}, type={}, baseRPS={}, duration={}s",
                targetUrl, testType, baseRps, durationSeconds);
        
        // Validate RPS
        if (baseRps > maxRps) {
            throw new IllegalArgumentException("RPS exceeds maximum allowed: " + maxRps);
        }
        
        LoadTestResult result = LoadTestResult.builder()
                .mode(TestRun.TestMode.REAL_TIME)
                .testType(testType)
                .build();
        
        List<RequestExecutionResult> allResults = Collections.synchronizedList(new ArrayList<>());
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        AtomicLong requestCounter = new AtomicLong(0);
        
        long startTime = System.currentTimeMillis();
        
        try {
            switch (testType) {
                case LOAD -> executeLoadTest(targetUrl, baseRps, durationSeconds, allResults, executor, requestCounter);
                case STRESS -> executeStressTest(targetUrl, baseRps, stepValue, durationSeconds, allResults, executor, requestCounter);
                case SPIKE -> executeSpikeTest(targetUrl, baseRps, durationSeconds, allResults, executor, requestCounter);
            }
        } catch (Exception e) {
            logger.error("Error during load test execution", e);
            result.setErrorMessage(e.getMessage());
        } finally {
            shutdownExecutor(executor);
        }
        
        long endTime = System.currentTimeMillis();
        result.setDurationMs(endTime - startTime);
        
        // Aggregate results
        result.setRequestMetrics(allResults);
        aggregateMetrics(result);
        
        logger.info("Load test completed: Total={}, Success={}, Failed={}, AvgRT={}ms",
                result.getTotalRequests(), result.getSuccessfulRequests(),
                result.getFailedRequests(), result.getAvgResponseTime());
        
        return result;
    }
    
    /**
     * LOAD Test - Constant RPS for full duration
     */
    private void executeLoadTest(
            String targetUrl,
            int rps,
            int durationSeconds,
            List<RequestExecutionResult> results,
            ExecutorService executor,
            AtomicLong requestCounter) throws InterruptedException {
        
        long intervalMs = 1000 / rps; // Time between requests
        long endTime = System.currentTimeMillis() + (durationSeconds * 1000L);
        
        while (System.currentTimeMillis() < endTime) {
            long requestStart = System.currentTimeMillis();
            
            executor.submit(() -> {
                RequestExecutionResult result = executeRequest(
                        targetUrl, requestCounter.incrementAndGet(), rps);
                results.add(result);
            });
            
            // Sleep to maintain RPS
            long elapsed = System.currentTimeMillis() - requestStart;
            long sleepTime = intervalMs - elapsed;
            if (sleepTime > 0) {
                Thread.sleep(sleepTime);
            }
        }
    }
    
    /**
     * STRESS Test - Gradually increase RPS
     */
    private void executeStressTest(
            String targetUrl,
            int startRps,
            int stepValue,
            int durationSeconds,
            List<RequestExecutionResult> results,
            ExecutorService executor,
            AtomicLong requestCounter) throws InterruptedException {
        
        int stepDuration = 10; // 10 seconds per step
        int numSteps = durationSeconds / stepDuration;
        
        for (int step = 0; step < numSteps; step++) {
            int currentRps = startRps + (step * stepValue);
            if (currentRps > maxRps) {
                currentRps = maxRps;
            }
            
            logger.info("STRESS test - Step {}: RPS = {}", step + 1, currentRps);
            
            executeLoadTest(targetUrl, currentRps, stepDuration, results, executor, requestCounter);
        }
    }
    
    /**
     * SPIKE Test - Sudden burst then return to normal
     */
    private void executeSpikeTest(
            String targetUrl,
            int normalRps,
            int durationSeconds,
            List<RequestExecutionResult> results,
            ExecutorService executor,
            AtomicLong requestCounter) throws InterruptedException {
        
        int spikeRps = normalRps * 5; // 5x spike
        int normalDuration = (int) (durationSeconds * 0.4); // 40% at normal
        int spikeDuration = (int) (durationSeconds * 0.2);  // 20% spike
        
        logger.info("SPIKE test - Normal phase: RPS = {}", normalRps);
        executeLoadTest(targetUrl, normalRps, normalDuration, results, executor, requestCounter);
        
        logger.info("SPIKE test - SPIKE phase: RPS = {}", spikeRps);
        executeLoadTest(targetUrl, spikeRps, spikeDuration, results, executor, requestCounter);
        
        logger.info("SPIKE test - Recovery phase: RPS = {}", normalRps);
        executeLoadTest(targetUrl, normalRps, normalDuration, results, executor, requestCounter);
    }
    
    /**
     * Execute single HTTP request and capture metrics
     */
    private RequestExecutionResult executeRequest(String url, long requestId, int currentRps) {
        long startTime = System.currentTimeMillis();
        
        RequestExecutionResult result = RequestExecutionResult.builder()
                .requestId(requestId)
                .timestamp(startTime)
                .currentRps(currentRps)
                .build();
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMillis(requestTimeout))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            result.setResponseTimeMs(responseTime);
            result.setStatusCode(response.statusCode());
            result.setSuccess(response.statusCode() >= 200 && response.statusCode() < 400);
            result.setResponseSize(response.body().length());
            
        } catch (IOException | InterruptedException e) {
            long responseTime = System.currentTimeMillis() - startTime;
            result.setResponseTimeMs(responseTime);
            result.setSuccess(false);
            result.setStatusCode(0);
            result.setErrorMessage(e.getMessage());
            
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
        
        return result;
    }
    
    /**
     * Aggregate individual request results into summary metrics
     */
    private void aggregateMetrics(LoadTestResult result) {
        List<RequestExecutionResult> metrics = result.getRequestMetrics();
        
        if (metrics.isEmpty()) {
            return;
        }
        
        result.setTotalRequests(metrics.size());
        result.setSuccessfulRequests(metrics.stream().filter(RequestExecutionResult::isSuccess).count());
        result.setFailedRequests(result.getTotalRequests() - result.getSuccessfulRequests());
        
        // Response time statistics
        List<Long> responseTimes = metrics.stream()
                .map(RequestExecutionResult::getResponseTimeMs)
                .sorted()
                .toList();
        
        if (!responseTimes.isEmpty()) {
            result.setMinResponseTime(responseTimes.get(0));
            result.setMaxResponseTime(responseTimes.get(responseTimes.size() - 1));
            result.setAvgResponseTime(responseTimes.stream()
                    .mapToDouble(Long::doubleValue)
                    .average()
                    .orElse(0.0));
            
            // Percentiles
            result.setMedianResponseTime(getPercentile(responseTimes, 50));
            result.setP95ResponseTime(getPercentile(responseTimes, 95));
            result.setP99ResponseTime(getPercentile(responseTimes, 99));
        }
        
        // Calculate actual RPS
        if (result.getDurationMs() > 0) {
            result.setActualRps((result.getTotalRequests() * 1000.0) / result.getDurationMs());
        }
    }
    
    /**
     * Calculate percentile value
     */
    private double getPercentile(List<Long> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0.0;
        }
        int index = (int) Math.ceil(percentile / 100.0 * sortedValues.size()) - 1;
        index = Math.max(0, Math.min(index, sortedValues.size() - 1));
        return sortedValues.get(index);
    }
    
    /**
     * Gracefully shutdown executor
     */
    private void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
