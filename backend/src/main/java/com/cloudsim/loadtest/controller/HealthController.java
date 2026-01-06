package com.cloudsim.loadtest.controller;

import com.cloudsim.loadtest.dto.ApiResponse;
import com.cloudsim.loadtest.realtime.RealTestConfig;
import com.cloudsim.loadtest.realtime.RealTestResult;
import com.cloudsim.loadtest.realtime.RealTimeLoadEngine;
import com.cloudsim.loadtest.entity.TestRun;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 */
@RestController
@RequestMapping
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
@Slf4j
public class HealthController {
    
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "status", "UP",
                "service", "Cloud Load Testing Platform",
                "version", "1.0.0"
        )));
    }
    
    /**
     * Test the real-time engine directly
     * GET /api/health/test-realtime?url=https://www.google.com&rps=5&duration=10
     */
    @GetMapping("/health/test-realtime")
    public ResponseEntity<Map<String, Object>> testRealTime(
            @RequestParam(defaultValue = "https://www.google.com") String url,
            @RequestParam(defaultValue = "5") int rps,
            @RequestParam(defaultValue = "10") int duration) {
        
        log.info("Testing real-time engine: url={}, rps={}, duration={}", url, rps, duration);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            RealTimeLoadEngine engine = new RealTimeLoadEngine();
            
            RealTestConfig config = RealTestConfig.builder()
                    .url(url)
                    .testType(TestRun.TestType.LOAD)
                    .requestsPerSecond(rps)
                    .durationSeconds(duration)
                    .timeoutMs(5000)
                    .build();
            
            RealTestResult result = engine.runTest(config);
            
            response.put("status", "SUCCESS");
            response.put("totalRequests", result.getTotalRequests());
            response.put("successCount", result.getSuccessCount());
            response.put("failureCount", result.getFailureCount());
            response.put("successRate", String.format("%.2f%%", result.getSuccessRate()));
            response.put("avgResponseTime", result.getAvgResponseTime() + "ms");
            response.put("minResponseTime", result.getMinResponseTime() + "ms");
            response.put("maxResponseTime", result.getMaxResponseTime() + "ms");
            response.put("p50", result.getMedianResponseTime() + "ms");
            response.put("p95", result.getP95ResponseTime() + "ms");
            response.put("p99", result.getP99ResponseTime() + "ms");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Real-time test failed", e);
            response.put("status", "FAILED");
            response.put("error", e.getMessage());
            response.put("type", e.getClass().getSimpleName());
            response.put("stack", e.getStackTrace()[0].toString());
            return ResponseEntity.status(500).body(response);
        }
    }
}
