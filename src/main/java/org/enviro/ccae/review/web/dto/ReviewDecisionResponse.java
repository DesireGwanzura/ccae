package org.enviro.ccae.review.web.dto;

import org.enviro.ccae.review.domain.DecisionType;
import org.enviro.ccae.review.domain.ReviewDecision;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ReviewDecisionResponse(
        Long id,
        Long reportId,
        String reviewerEmail,
        DecisionType decision,
        BigDecimal overrideScore,
        String comments,
        OffsetDateTime reviewedAt
) {
    public static ReviewDecisionResponse fromEntity(ReviewDecision decision) {
        return new ReviewDecisionResponse(
                decision.getId(),
                decision.getReportId(),
                decision.getReviewerEmail(),
                decision.getDecision(),
                decision.getOverrideScore(),
                decision.getComments(),
                decision.getReviewedAt()
        );
    }
}
