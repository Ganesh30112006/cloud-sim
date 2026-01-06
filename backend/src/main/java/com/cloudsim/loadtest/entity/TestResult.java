package com.cloudsim.loadtest.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TestResult Entity - Stores aggregated test metrics
 */
@Entity
@Table(name = "test_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_run_id", nullable = false, unique = true)
    private TestRun testRun;
    
    // Request Metrics
    @Column(nullable = false)
    @Builder.Default
    private Long totalRequests = 0L;
    
    @Column(nullable = false)
    @Builder.Default
    private Long successfulRequests = 0L;
    
    @Column(nullable = false)
    @Builder.Default
    private Long failedRequests = 0L;
    
    // Response Time Metrics (in milliseconds)
    @Column(nullable = false)
    @Builder.Default
    private Double avgResponseTime = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double minResponseTime = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double maxResponseTime = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double medianResponseTime = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double p95ResponseTime = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double p99ResponseTime = 0.0;
    
    // Throughput
    @Column(nullable = false)
    @Builder.Default
    private Double actualRps = 0.0;
    
    // VM Utilization (for simulation mode)
    @Column(nullable = false)
    @Builder.Default
    private Double avgCpuUtilization = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double avgMemoryUtilization = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double peakCpuUtilization = 0.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Double peakMemoryUtilization = 0.0;
    
    // Error Details
    @Column(columnDefinition = "TEXT")
    private String errorMessage;
}
