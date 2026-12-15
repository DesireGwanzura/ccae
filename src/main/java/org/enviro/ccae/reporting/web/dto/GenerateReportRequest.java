package org.enviro.ccae.reporting.web.dto;

import org.enviro.ccae.reporting.domain.SeverityLevel;

import java.util.List;

public record GenerateReportRequest(
        Long assessmentResultId,
        String candidateEmail,
        String summaryNotes,
        List<FindingEvidenceDto> findings
) {
    public record FindingEvidenceDto(
            SeverityLevel severity,
            String category,
            String description,
            String filePath,
            Integer lineNumber,
            String snippet
    ) {}
}
