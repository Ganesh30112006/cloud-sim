package com.cloudsim.loadtest.repository;

import com.cloudsim.loadtest.entity.TestRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * TestRun Repository - Data access layer for TestRun entity
 */
@Repository
public interface TestRunRepository extends JpaRepository<TestRun, Long> {
    
    List<TestRun> findByUserId(Long userId);
    
    List<TestRun> findByUserIdOrderByStartedAtDesc(Long userId);
    
    List<TestRun> findAllByOrderByStartedAtDesc();
    
    @Query("SELECT t FROM TestRun t WHERE t.status = :status")
    List<TestRun> findByStatus(TestRun.TestStatus status);
}
