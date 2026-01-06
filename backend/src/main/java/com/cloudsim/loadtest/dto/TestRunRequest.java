package com.cloudsim.loadtest.dto;

import com.cloudsim.loadtest.entity.TestRun;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Test Run Request DTO - User input for creating a test
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestRunRequest {
    
    @NotNull(message = "Mode is required")
    private TestRun.TestMode mode;
    
    @NotNull(message = "Test type is required")
    private TestRun.TestType testType;
    
    // Required for REAL_TIME mode
    private String applicationUrl;
    
    @NotNull(message = "RPS is required")
    @Min(value = 1, message = "RPS must be at least 1")
    @Max(value = 1000, message = "RPS cannot exceed 1000")
    private Integer requestsPerSecond;
    
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 second")
    @Max(value = 3600, message = "Duration cannot exceed 3600 seconds (1 hour)")
    private Integer durationSeconds;
    
    @Min(value = 0, message = "Step value cannot be negative")
    @Builder.Default
    private Integer stepValue = 0;
    
    // VM Configuration
    @NotNull(message = "VM CPU cores is required")
    @Min(value = 1, message = "VM must have at least 1 CPU core")
    @Max(value = 32, message = "VM cannot have more than 32 CPU cores")
    private Integer vmCpuCores;
    
    @NotNull(message = "VM memory is required")
    @Min(value = 512, message = "VM must have at least 512 MB memory")
    @Max(value = 65536, message = "VM cannot have more than 64 GB memory")
    private Integer vmMemoryMB;
}
