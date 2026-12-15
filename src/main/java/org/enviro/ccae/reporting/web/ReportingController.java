package org.enviro.ccae.reporting.web;

import org.enviro.ccae.reporting.domain.AssessmentReport;
import org.enviro.ccae.reporting.service.ReportingService;
import org.enviro.ccae.reporting.web.dto.AssessmentReportResponse;
import org.enviro.ccae.reporting.web.dto.GenerateReportRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportingController {

    private final ReportingService service;

    public ReportingController(ReportingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentReportResponse generateReport(@RequestBody GenerateReportRequest request) {
        AssessmentReport report = service.generateReport(request);
        return AssessmentReportResponse.fromEntity(report);
    }

    @GetMapping("/{id}")
    public AssessmentReportResponse getReport(@PathVariable Long id) {
        return AssessmentReportResponse.fromEntity(service.getReport(id));
    }

    @GetMapping("/assessment/{assessmentResultId}")
    public AssessmentReportResponse getReportByAssessmentResult(@PathVariable Long assessmentResultId) {
        return AssessmentReportResponse.fromEntity(service.getReportByAssessmentResult(assessmentResultId));
    }
}
