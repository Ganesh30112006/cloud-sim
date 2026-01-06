package com.cloudsim.loadtest.repository;

import com.cloudsim.loadtest.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    
    Optional<TestResult> findByTestRunId(Long testRunId);
}
