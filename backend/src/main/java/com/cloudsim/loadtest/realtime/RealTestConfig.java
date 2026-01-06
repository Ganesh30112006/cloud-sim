package com.cloudsim.loadtest.realtime;

import com.cloudsim.loadtest.entity.TestRun.TestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration for real-time load testing.
 * 
 * This class encapsulates all parameters needed to execute a real-time test
 * against an actual HTTP endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealTestConfig {
    
    /**
     * Target URL to test (e.g., "http://localhost:8080/api/health")
     */
    private String url;
    
    /**
     * Type of test to perform:
     * - LOAD: Constant RPS for full duration
     * - STRESS: Gradually increasing RPS
     * - SPIKE: Sudden bursts of traffic
     */
    private TestType testType;
    
    /**
     * Initial requests per second
     */
    private int requestsPerSecond;
    
    /**
     * Duration of the test in seconds
     */
    private int durationSeconds;
    
    /**
     * RPS increment for STRESS tests
     * (e.g., step=5 means RPS increases by 5 every second)
     */
    private int step;
    
    /**
     * HTTP request timeout in milliseconds
     */
    private int timeoutMs;
    
    /**
     * Validates the configuration before test execution
     */
    public void validate() {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        if (testType == null) {
            throw new IllegalArgumentException("Test type cannot be null");
        }
        if (requestsPerSecond <= 0) {
            throw new IllegalArgumentException("Requests per second must be positive");
        }
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("Timeout must be positive");
        }
        if (testType == TestType.STRESS && step <= 0) {
            throw new IllegalArgumentException("Step must be positive for STRESS tests");
        }
    }
}
