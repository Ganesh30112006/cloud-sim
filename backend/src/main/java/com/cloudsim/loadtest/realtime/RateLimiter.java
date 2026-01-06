package com.cloudsim.loadtest.realtime;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate limiter that maintains precise requests-per-second control.
 * 
 * Uses ScheduledExecutorService to schedule requests at exact intervals
 * without tight loops or sleep inaccuracies.
 * 
 * Thread-safe and can handle dynamic RPS changes.
 */
@Slf4j
public class RateLimiter {
    
    private final ScheduledExecutorService scheduler;
    private final int maxRps;
    
    /**
     * Creates a rate limiter with a maximum RPS limit
     * 
     * @param maxRps Maximum requests per second allowed (safety limit)
     */
    public RateLimiter(int maxRps) {
        this.maxRps = maxRps;
        this.scheduler = Executors.newScheduledThreadPool(
                Math.min(Runtime.getRuntime().availableProcessors() * 2, 20),
                new ThreadFactory() {
                    private final AtomicInteger counter = new AtomicInteger(0);
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "RateLimiter-" + counter.incrementAndGet());
                        t.setDaemon(true);
                        return t;
                    }
                }
        );
        
        log.info("Rate limiter initialized with max RPS: {}", maxRps);
    }
    
    /**
     * Schedules tasks at a specified rate (requests per second).
     * 
     * WARNING: This will send real traffic. Ensure target can handle the load.
     * 
     * @param rps Requests per second to maintain
     * @param durationSeconds How long to run
     * @param task The task to execute for each request
     * @return CountDownLatch that completes when all requests are scheduled
     */
    public CountDownLatch scheduleAtRate(int rps, int durationSeconds, Runnable task) {
        // Safety check
        int actualRps = Math.min(rps, maxRps);
        if (actualRps < rps) {
            log.warn("Requested RPS {} exceeds max limit {}. Capping at {}", rps, maxRps, actualRps);
        }
        
        int totalRequests = actualRps * durationSeconds;
        CountDownLatch latch = new CountDownLatch(totalRequests);
        
        // Calculate delay between requests (in milliseconds)
        // For RPS=10, we need 1000ms/10 = 100ms between requests
        long delayMs = 1000 / actualRps;
        
        log.info("Scheduling {} requests at {} RPS (delay: {}ms) for {}s", 
                 totalRequests, actualRps, delayMs, durationSeconds);
        
        // Schedule all requests upfront
        for (int i = 0; i < totalRequests; i++) {
            long delay = i * delayMs;
            
            scheduler.schedule(() -> {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            }, delay, TimeUnit.MILLISECONDS);
        }
        
        return latch;
    }
    
    /**
     * Schedules tasks with increasing rate (for STRESS tests).
     * 
     * @param startRps Starting requests per second
     * @param step RPS increase per second
     * @param durationSeconds Total duration
     * @param task The task to execute
     * @return CountDownLatch that completes when all requests are scheduled
     */
    public CountDownLatch scheduleWithIncreasingRate(int startRps, int step, 
                                                     int durationSeconds, Runnable task) {
        // Calculate total requests (arithmetic series)
        int totalRequests = 0;
        for (int i = 0; i < durationSeconds; i++) {
            int currentRps = Math.min(startRps + (i * step), maxRps);
            totalRequests += currentRps;
        }
        
        CountDownLatch latch = new CountDownLatch(totalRequests);
        
        log.info("Scheduling stress test: start={} RPS, step={}, duration={}s, total={} requests", 
                 startRps, step, durationSeconds, totalRequests);
        
        long currentDelay = 0;
        
        // Schedule requests for each second with increasing RPS
        for (int second = 0; second < durationSeconds; second++) {
            int currentRps = Math.min(startRps + (second * step), maxRps);
            long intervalMs = 1000 / currentRps;
            
            for (int req = 0; req < currentRps; req++) {
                final long delay = currentDelay + (req * intervalMs);
                
                scheduler.schedule(() -> {
                    try {
                        task.run();
                    } finally {
                        latch.countDown();
                    }
                }, delay, TimeUnit.MILLISECONDS);
            }
            
            currentDelay += 1000; // Move to next second
        }
        
        return latch;
    }
    
    /**
     * Schedules tasks with spike pattern (for SPIKE tests).
     * 
     * Pattern: normal → BURST (5x) → normal
     * 
     * @param normalRps Normal requests per second
     * @param durationSeconds Total duration
     * @param task The task to execute
     * @return CountDownLatch that completes when all requests are scheduled
     */
    public CountDownLatch scheduleWithSpikePattern(int normalRps, int durationSeconds, Runnable task) {
        int spikeDuration = Math.max(1, durationSeconds / 3);  // 33% spike
        int normalDuration = durationSeconds - spikeDuration;   // 67% normal
        
        int spikeRps = Math.min(normalRps * 5, maxRps);  // 5x burst
        
        int totalRequests = (spikeRps * spikeDuration) + (normalRps * normalDuration);
        CountDownLatch latch = new CountDownLatch(totalRequests);
        
        log.info("Scheduling spike test: normal={} RPS, spike={} RPS, duration={}s, total={} requests",
                 normalRps, spikeRps, durationSeconds, totalRequests);
        
        long currentDelay = 0;
        
        // Phase 1: Spike (33% of duration)
        long spikeIntervalMs = 1000 / spikeRps;
        for (int i = 0; i < spikeRps * spikeDuration; i++) {
            final long delay = currentDelay;
            scheduler.schedule(() -> {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            }, delay, TimeUnit.MILLISECONDS);
            currentDelay += spikeIntervalMs;
        }
        
        // Adjust to start of next phase
        currentDelay = spikeDuration * 1000L;
        
        // Phase 2: Normal (67% of duration)
        long normalIntervalMs = 1000 / normalRps;
        for (int i = 0; i < normalRps * normalDuration; i++) {
            final long delay = currentDelay;
            scheduler.schedule(() -> {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            }, delay, TimeUnit.MILLISECONDS);
            currentDelay += normalIntervalMs;
        }
        
        return latch;
    }
    
    /**
     * Shuts down the scheduler gracefully
     */
    public void shutdown() {
        log.info("Shutting down rate limiter...");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
