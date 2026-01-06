package com.cloudsim.loadtest.controller;

import com.cloudsim.loadtest.dto.TestRequest;
import com.cloudsim.loadtest.dto.TestResponse;
import com.cloudsim.loadtest.dto.TestRunResponse;
import com.cloudsim.loadtest.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Test Controller - Handles test execution and retrieval endpoints
 * Secured endpoints - requires authentication and proper roles
 */
@RestController
@RequestMapping("/tests")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "http://localhost:5174"})
public class TestController {
    
    private final TestService testService;
    
    /**
     * Run a new load test
     * POST /tests/run
     * Requires ADMIN or TESTER role
     */
    @PostMapping("/run")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<?> runTest(@Valid @RequestBody TestRequest request) {
        try {
            TestResponse response = testService.runTest(request);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid test request", e);
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Test execution failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Test execution failed: " + e.getMessage()));
        }
    }
    
    /**
     * Get current user's test runs
     * GET /tests/my
     * Requires authentication
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER', 'VIEWER')")
    public ResponseEntity<List<TestRunResponse>> getMyTests() {
        try {
            List<TestRunResponse> tests = testService.getMyTests();
            return ResponseEntity.ok(tests);
        } catch (Exception e) {
            log.error("Failed to retrieve tests", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get all test runs (admin only)
     * GET /tests/all
     * Requires ADMIN role
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TestRunResponse>> getAllTests() {
        try {
            List<TestRunResponse> tests = testService.getAllTests();
            return ResponseEntity.ok(tests);
        } catch (Exception e) {
            log.error("Failed to retrieve all tests", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get test run by ID
     * GET /tests/{id}
     * Requires authentication
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER', 'VIEWER')")
    public ResponseEntity<?> getTestById(@PathVariable Long id) {
        try {
            TestRunResponse testRun = testService.getTestById(id);
            return ResponseEntity.ok(testRun);
        } catch (Exception e) {
            log.error("Test run not found: {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Test run not found"));
        }
    }
    
    /**
     * Error response wrapper
     */
    private record ErrorResponse(String message) {}
}
