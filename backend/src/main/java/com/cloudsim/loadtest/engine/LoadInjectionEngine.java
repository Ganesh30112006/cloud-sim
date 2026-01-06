package com.cloudsim.loadtest.engine;

import com.cloudsim.loadtest.entity.RequestMetric;
import com.cloudsim.loadtest.entity.TestRun;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Real-Time Load Injection Engine
 * Executes actual HTTP requests to target URLs with configurable load patterns
 * Supports LOAD, STRESS, and SPIKE test types
 */
@Slf4j
public class LoadInjectionEngine {
    
    private final HttpClient httpClient;
    private final ScheduledExecutorService scheduler;
    private final ExecutorService requestExecutor;
    private final int requestTimeoutMs;
    
    // Metrics tracking
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong successfulRequests = new AtomicLong(0);
    private final AtomicLong failedRequests = new AtomicLong(0);
    private final ConcurrentLinkedQueue<Long> responseTimes = new ConcurrentLinkedQueue<>();
    private final List<RequestMetric> requestMetrics = new CopyOnWriteArrayList<>();
    
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger currentRps = new AtomicInteger(0);
    
    public LoadInjectionEngine(int maxThreads, int requestTimeoutMs) {
        this.requestTimeoutMs = requestTimeoutMs;
        
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(requestTimeoutMs))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.requestExecutor = Executors.newFixedThreadPool(maxThreads);
    }
    
    /**
     * Execute load test based on test configuration
     */
    public LoadTestResult executeTest(LoadTestConfig config) {
        log.info("Starting load test: type={}, url={}, rps={}, duration={}s", 
                config.getTestType(), config.getUrl(), config.getRequestsPerSecond(), 
                config.getDurationSeconds());
        
        running.set(true);
        LocalDateTime startTime = LocalDateTime.now();
        
        try {
            switch (config.getTestType()) {
                case LOAD -> executeLoadTest(config);
                case STRESS -> executeStressTest(config);
                case SPIKE -> executeSpikeTest(config);
            }
        } catch (Exception e) {
            log.error("Error during test execution", e);
            return buildErrorResult(startTime, e);
        } finally {
            running.set(false);
        }
        
        return buildResult(startTime);
    }
    
    /**
     * LOAD TEST: Constant RPS for full duration
     */
    private void executeLoadTest(LoadTestConfig config) throws InterruptedException {
        int rps = config.getRequestsPerSecond();
        int duration = config.getDurationSeconds();
        currentRps.set(rps);
        
        // Calculate interval between requests (in milliseconds)
        long intervalMs = 1000 / rps;
        
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                () -> sendRequest(config.getUrl(), rps),
                0,
                intervalMs,
                TimeUnit.MILLISECONDS
        );
        
        // Wait for test duration
        TimeUnit.SECONDS.sleep(duration);
        future.cancel(false);
    }
    
    /**
     * STRESS TEST: Gradually increase RPS using step value
     */
    private void executeStressTest(LoadTestConfig config) throws InterruptedException {
        int initialRps = config.getRequestsPerSecond();
        int step = config.getStep() != null ? config.getStep() : 5;
        int duration = config.getDurationSeconds();
        int stepDuration = 10; // seconds per step
        
        int steps = duration / stepDuration;
        
        for (int i = 0; i < steps && running.get(); i++) {
            int rps = initialRps + (i * step);
            currentRps.set(rps);
            
            log.info("Stress test step {}: RPS = {}", i + 1, rps);
            
            long intervalMs = 1000 / rps;
            ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                    () -> sendRequest(config.getUrl(), rps),
                    0,
                    intervalMs,
                    TimeUnit.MILLISECONDS
            );
            
            TimeUnit.SECONDS.sleep(stepDuration);
            future.cancel(false);
        }
    }
    
    /**
     * SPIKE TEST: Sudden burst of traffic, then normal load
     */
    private void executeSpikeTest(LoadTestConfig config) throws InterruptedException {
        int normalRps = config.getRequestsPerSecond();
        int spikeRps = normalRps * 5; // 5x normal load
        int duration = config.getDurationSeconds();
        
        // Spike duration (10% of total test)
        int spikeDuration = Math.max(5, duration / 10);
        int normalDuration = duration - spikeDuration;
        
        // Execute spike
        log.info("Executing spike: {} RPS for {} seconds", spikeRps, spikeDuration);
        currentRps.set(spikeRps);
        executeConstantLoad(config.getUrl(), spikeRps, spikeDuration);
        
        // Back to normal load
        log.info("Back to normal load: {} RPS for {} seconds", normalRps, normalDuration);
        currentRps.set(normalRps);
        executeConstantLoad(config.getUrl(), normalRps, normalDuration);
    }
    
    /**
     * Execute constant load for specified duration
     */
    private void executeConstantLoad(String url, int rps, int durationSeconds) 
            throws InterruptedException {
        long intervalMs = 1000 / rps;
        
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
                () -> sendRequest(url, rps),
                0,
                intervalMs,
                TimeUnit.MILLISECONDS
        );
        
        TimeUnit.SECONDS.sleep(durationSeconds);
        future.cancel(false);
    }
    
    /**
     * Send individual HTTP request and record metrics
     */
    private void sendRequest(String url, int rps) {
        requestExecutor.submit(() -> {
            long startTime = System.currentTimeMillis();
            boolean success = false;
            Integer statusCode = null;
            String errorMessage = null;
            
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofMillis(requestTimeoutMs))
                        .GET()
                        .build();
                
                HttpResponse<String> response = httpClient.send(
                        request, 
                        HttpResponse.BodyHandlers.ofString()
                );
                
                statusCode = response.statusCode();
                success = (statusCode >= 200 && statusCode < 400);
                
                if (success) {
                    successfulRequests.incrementAndGet();
                } else {
                    failedRequests.incrementAndGet();
                    errorMessage = "HTTP " + statusCode;
                }
                
            } catch (Exception e) {
                failedRequests.incrementAndGet();
                errorMessage = e.getMessage();
                log.debug("Request failed: {}", e.getMessage());
            }
            
            long responseTime = System.currentTimeMillis() - startTime;
            totalRequests.incrementAndGet();
            responseTimes.add(responseTime);
            
            // Record metric
            RequestMetric metric = RequestMetric.builder()
                    .timestamp(LocalDateTime.now())
                    .responseTime(responseTime)
                    .statusCode(statusCode)
                    .success(success)
                    .errorMessage(errorMessage)
                    .currentRps(rps)
                    .build();
            
            requestMetrics.add(metric);
        });
    }
    
    /**
     * Build result from collected metrics
     */
    private LoadTestResult buildResult(LocalDateTime startTime) {
        List<Long> times = new ArrayList<>(responseTimes);
        
        double avgResponseTime = times.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);
        
        long minResponseTime = times.stream()
                .mapToLong(Long::longValue)
                .min()
                .orElse(0L);
        
        long maxResponseTime = times.stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        
        long durationMs = Duration.between(startTime, LocalDateTime.now()).toMillis();
        double throughput = (totalRequests.get() * 1000.0) / durationMs;
        
        return LoadTestResult.builder()
                .totalRequests(totalRequests.get())
                .successfulRequests(successfulRequests.get())
                .failedRequests(failedRequests.get())
                .averageResponseTime(avgResponseTime)
                .minResponseTime((double) minResponseTime)
                .maxResponseTime((double) maxResponseTime)
                .throughput(throughput)
                .requestMetrics(new ArrayList<>(requestMetrics))
                .success(true)
                .build();
    }
    
    /**
     * Build error result
     */
    private LoadTestResult buildErrorResult(LocalDateTime startTime, Exception e) {
        return LoadTestResult.builder()
                .totalRequests(totalRequests.get())
                .successfulRequests(successfulRequests.get())
                .failedRequests(failedRequests.get())
                .success(false)
                .errorMessage(e.getMessage())
                .build();
    }
    
    /**
     * Shutdown the engine gracefully
     */
    public void shutdown() {
        running.set(false);
        scheduler.shutdown();
        requestExecutor.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            if (!requestExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                requestExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            requestExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Load test configuration
     */
    @Data
    @Builder
    public static class LoadTestConfig {
        private TestRun.TestType testType;
        private String url;
        private int requestsPerSecond;
        private int durationSeconds;
        private Integer step;
    }
    
    /**
     * Load test result
     */
    @Data
    @Builder
    public static class LoadTestResult {
        private long totalRequests;
        private long successfulRequests;
        private long failedRequests;
        private double averageResponseTime;
        private double minResponseTime;
        private double maxResponseTime;
        private double throughput;
        private List<RequestMetric> requestMetrics;
        private boolean success;
        private String errorMessage;
    }
}
