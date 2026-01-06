package com.cloudsim.loadtest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main Application Class for Cloud Load Testing Backend
 * 
 * This is a production-grade Spring Boot backend for cloud simulation 
 * and real-time load testing platform.
 * 
 * Features:
 * - JWT-based authentication
 * - Role-based access control (ADMIN, TESTER, VIEWER)
 * - Real-time HTTP load injection
 * - Support for LOAD, STRESS, and SPIKE tests
 * - PostgreSQL persistence
 * - RESTful API
 */
@SpringBootApplication
@EnableAsync
public class LoadTestApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LoadTestApplication.class, args);
    }
}
