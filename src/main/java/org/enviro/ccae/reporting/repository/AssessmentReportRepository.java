package org.enviro.ccae.reporting.repository;

import org.enviro.ccae.reporting.domain.AssessmentReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssessmentReportRepository extends JpaRepository<AssessmentReport, Long> {
    Optional<AssessmentReport> findByAssessmentResultId(Long assessmentResultId);
    Optional<AssessmentReport> findByReportReference(String reportReference);
}
