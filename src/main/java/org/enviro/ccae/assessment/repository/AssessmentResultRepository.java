package org.enviro.ccae.assessment.repository;

import org.enviro.ccae.assessment.domain.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    Optional<AssessmentResult> findByExecutionJobId(Long executionJobId);
}
