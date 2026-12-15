package org.enviro.ccae.submission.repository;

import org.enviro.ccae.submission.domain.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long assignmentId);
    List<Submission> findByCandidateEmail(String candidateEmail);
    Optional<Submission> findBySourceFingerprint(String sourceFingerprint);
}
