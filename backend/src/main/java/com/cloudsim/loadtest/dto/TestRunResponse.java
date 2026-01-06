package com.cloudsim.loadtest.dto;

import com.cloudsim.loadtest.entity.TestRun;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Test Run Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestRunResponse {
    
    private Long id;
    private String username;
    private TestRun.TestMode mode;
    private TestRun.TestType testType;
    private String applicationUrl;
    private Integer requestsPerSecond;
    private Integer durationSeconds;
    private Integer stepValue;
    private Integer vmCpuCores;
    private Integer vmMemoryMB;
    private TestRun.TestStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    
    // Summary metrics
    private Long totalRequests;
    private Long successfulRequests;
    private Long failedRequests;
    private Double averageResponseTime;
    private Double throughput;
    private String errorMessage;
}
