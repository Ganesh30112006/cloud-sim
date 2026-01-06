package com.cloudsim.loadtest.engine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request Execution Result - Captures metrics from a single HTTP request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestExecutionResult {
    
    private long requestId;
    private long timestamp;
    private long responseTimeMs;
    private int statusCode;
    private boolean success;
    private String errorMessage;
    private long requestSize;
    private long responseSize;
    private int currentRps;
}
