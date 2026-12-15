package org.enviro.ccae.assessment.web.dto;

import org.enviro.ccae.assessment.domain.AssessmentResult;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AssessmentResponse(
        Long id,
        Long executionJobId,
        Integer totalTests,
        Integer passedTests,
        Integer failedTests,
        Integer skippedTests,
        Boolean protectedTestsPassed,
        BigDecimal qualityScore,
        BigDecimal finalScore,
        String feedbackSummary,
        OffsetDateTime assessedAt,
        List<RubricScoreDto> rubricScores
) {
    public record RubricScoreDto(
            Long id,
            Long rubricItemId,
            BigDecimal scoreAwarded,
            String notes
    ) {}

    public static AssessmentResponse fromEntity(AssessmentResult result) {
        var rubricDtos = result.getRubricScores().stream()
                .map(r -> new RubricScoreDto(r.getId(), r.getRubricItemId(), r.getScoreAwarded(), r.getNotes()))
                .toList();

        return new AssessmentResponse(
                result.getId(),
                result.getExecutionJobId(),
                result.getTotalTests(),
                result.getPassedTests(),
                result.getFailedTests(),
                result.getSkippedTests(),
                result.getProtectedTestsPassed(),
                result.getQualityScore(),
                result.getFinalScore(),
                result.getFeedbackSummary(),
                result.getAssessedAt(),
                rubricDtos
        );
    }
}
