package com.cloudsim.loadtest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Test execution response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResponse {
    
    private Long id;
    private String status;
    private String message;
}
