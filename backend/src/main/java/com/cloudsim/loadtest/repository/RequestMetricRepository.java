package com.cloudsim.loadtest.repository;

import com.cloudsim.loadtest.entity.RequestMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * RequestMetric Repository - Data access layer for RequestMetric entity
 */
@Repository
public interface RequestMetricRepository extends JpaRepository<RequestMetric, Long> {
    
    List<RequestMetric> findByTestRunId(Long testRunId);
    
    List<RequestMetric> findByTestRunIdOrderByTimestampAsc(Long testRunId);
}
