package com.cloudsim.loadtest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Test execution request DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestRequest {
    
    private String mode;  // SIMULATION or REAL_TIME
    
    @NotBlank(message = "Test type is required")
    private String testType;  // LOAD, STRESS, SPIKE
    
    private String applicationUrl;  // Optional for SIMULATION mode
    
    @NotNull(message = "Requests per second is required")
    @Min(value = 1, message = "Requests per second must be at least 1")
    private Integer requestsPerSecond;
    
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 second")
    private Integer durationSeconds;
    
    private Integer stepValue;  // For stress tests
    
    // VM configuration - only required for SIMULATION mode
    // For REAL_TIME mode, these can be null as we're testing actual apps
    private Integer vmCpuCores;
    
    private Integer vmMemoryMB;
}
