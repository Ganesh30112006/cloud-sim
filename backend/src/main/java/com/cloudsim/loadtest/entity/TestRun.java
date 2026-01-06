package com.cloudsim.loadtest.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TestRun entity representing a complete load test execution
 * Stores test configuration and aggregated results
 */
@Entity
@Table(name = "test_runs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRun {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TestMode mode;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TestType testType;
    
    @Column(length = 500)
    private String applicationUrl;
    
    @Column(nullable = false)
    private Integer requestsPerSecond;
    
    @Column(nullable = false)
    private Integer durationSeconds;
    
    @Column
    private Integer stepValue;  // For stress tests
    
    // VM Configuration
    @Column(nullable = false)
    @Builder.Default
    private Integer vmCpuCores = 4;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer vmMemoryMB = 4096;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TestStatus status = TestStatus.PENDING;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime startedAt;
    
    @Column
    private LocalDateTime completedAt;
    
    // Aggregated metrics
    @Column
    private Long totalRequests;
    
    @Column
    private Long successfulRequests;
    
    @Column
    private Long failedRequests;
    
    @Column
    private Double averageResponseTime;  // milliseconds
    
    @Column
    private Double minResponseTime;
    
    @Column
    private Double maxResponseTime;
    
    @Column
    private Double throughput;  // requests per second
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage;
    
    @OneToMany(mappedBy = "testRun", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<RequestMetric> requestMetrics = new ArrayList<>();
    
    /**
     * Test mode - simulation or real-time
     */
    public enum TestMode {
        SIMULATION,  // Simulated performance behavior
        REAL_TIME    // Actual HTTP requests
    }
    
    /**
     * Test types supported by the load testing engine
     */
    public enum TestType {
        LOAD,    // Constant RPS for full duration
        STRESS,  // Gradually increase RPS
        SPIKE    // Sudden burst then normal
    }
    
    /**
     * Test execution status
     */
    public enum TestStatus {
        PENDING,     // Test queued
        RUNNING,     // Test in progress
        COMPLETED,   // Test finished successfully
        FAILED,      // Test encountered errors
        CANCELLED    // Test stopped by user
    }
}
