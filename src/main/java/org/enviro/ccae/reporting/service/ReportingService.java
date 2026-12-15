package org.enviro.ccae.reporting.service;

import org.enviro.ccae.assessment.domain.AssessmentResult;
import org.enviro.ccae.assessment.service.AssessmentService;
import org.enviro.ccae.reporting.domain.AssessmentReport;
import org.enviro.ccae.reporting.domain.FindingEvidence;
import org.enviro.ccae.reporting.exception.ReportNotFoundException;
import org.enviro.ccae.reporting.repository.AssessmentReportRepository;
import org.enviro.ccae.reporting.web.dto.GenerateReportRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ReportingService {

    private final AssessmentReportRepository reportRepository;
    private final AssessmentService assessmentService;

    public ReportingService(AssessmentReportRepository reportRepository, AssessmentService assessmentService) {
        this.reportRepository = reportRepository;
        this.assessmentService = assessmentService;
    }

    public AssessmentReport generateReport(GenerateReportRequest request) {
        AssessmentResult assessment = assessmentService.getAssessment(request.assessmentResultId());

        String reportRef = "RPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String status = assessment.getFinalScore().doubleValue() >= 70.0 ? "PASSED" : "FAILED";

        AssessmentReport report = new AssessmentReport(
                assessment.getId(),
                reportRef,
                request.candidateEmail(),
                status,
                request.summaryNotes()
        );

        if (request.findings() != null) {
            request.findings().forEach(f ->
                    report.addFinding(new FindingEvidence(f.severity(), f.category(), f.description(), f.filePath(), f.lineNumber(), f.snippet()))
            );
        }

        return reportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public AssessmentReport getReport(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ReportNotFoundException("Report not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public AssessmentReport getReportByAssessmentResult(Long assessmentResultId) {
        return reportRepository.findByAssessmentResultId(assessmentResultId)
                .orElseThrow(() -> new ReportNotFoundException("Report not found for assessment result id: " + assessmentResultId));
    }
}
