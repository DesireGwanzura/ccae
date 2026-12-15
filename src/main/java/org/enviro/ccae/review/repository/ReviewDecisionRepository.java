package org.enviro.ccae.review.repository;

import org.enviro.ccae.review.domain.ReviewDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewDecisionRepository extends JpaRepository<ReviewDecision, Long> {
    Optional<ReviewDecision> findByReportId(Long reportId);
}
