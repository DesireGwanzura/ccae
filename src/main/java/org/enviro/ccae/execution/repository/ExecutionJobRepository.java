package org.enviro.ccae.execution.repository;

import org.enviro.ccae.execution.domain.ExecutionJob;
import org.enviro.ccae.execution.domain.ExecutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutionJobRepository extends JpaRepository<ExecutionJob, Long> {
    List<ExecutionJob> findBySubmissionId(Long submissionId);
    List<ExecutionJob> findByStatus(ExecutionStatus status);
}
