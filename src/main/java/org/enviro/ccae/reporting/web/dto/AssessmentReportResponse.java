package org.enviro.ccae.reporting.web.dto;

import org.enviro.ccae.reporting.domain.AssessmentReport;
import org.enviro.ccae.reporting.domain.SeverityLevel;

import java.time.OffsetDateTime;
import java.util.List;

public record AssessmentReportResponse(
        Long id,
        Long assessmentResultId,
        String reportReference,
        String candidateEmail,
        String overallStatus,
        String summaryNotes,
        OffsetDateTime generatedAt,
        List<FindingEvidenceDto> findings
) {
    public record FindingEvidenceDto(
            Long id,
            SeverityLevel severity,
            String category,
            String description,
            String filePath,
            Integer lineNumber,
            String snippet
    ) {}

    public static AssessmentReportResponse fromEntity(AssessmentReport report) {
        var findingDtos = report.getFindings().stream()
                .map(f -> new FindingEvidenceDto(f.getId(), f.getSeverity(), f.getCategory(), f.getDescription(), f.getFilePath(), f.getLineNumber(), f.getSnippet()))
                .toList();

        return new AssessmentReportResponse(
                report.getId(),
                report.getAssessmentResultId(),
                report.getReportReference(),
                report.getCandidateEmail(),
                report.getOverallStatus(),
                report.getSummaryNotes(),
                report.getGeneratedAt(),
                findingDtos
        );
    }
}
