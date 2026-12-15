package org.enviro.ccae.assessment.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record EvaluateSubmissionRequest(
        Long executionJobId,
        Integer totalTests,
        Integer passedTests,
        Integer failedTests,
        Integer skippedTests,
        Boolean protectedTestsPassed,
        BigDecimal qualityScore,
        List<RubricScoreItemDto> rubricScores
) {
    public record RubricScoreItemDto(
            Long rubricItemId,
            BigDecimal scoreAwarded,
            String notes
    ) {}
}
