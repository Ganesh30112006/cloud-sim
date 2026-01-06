package com.cloudsim.loadtest.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * RequestMetric entity for storing individual request execution data
 * Captures detailed metrics for each HTTP request during load testing
 */
@Entity
@Table(name = "request_metrics", indexes = {
    @Index(name = "idx_test_run_timestamp", columnList = "test_run_id,timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestMetric {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_run_id", nullable = false)
    private TestRun testRun;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(nullable = false)
    private Long responseTime;  // milliseconds
    
    @Column
    private Integer statusCode;
    
    @Column(nullable = false)
    private Boolean success;
    
    @Column(length = 1000)
    private String errorMessage;
    
    @Column
    private Long requestSize;  // bytes
    
    @Column
    private Long responseSize;  // bytes
    
    @Column(nullable = false)
    private Integer currentRps;  // RPS at the time of this request
    
    // VM metrics (for simulation mode)
    @Column
    private Double cpuUtilization;
    
    @Column
    private Double memoryUtilization;
}
