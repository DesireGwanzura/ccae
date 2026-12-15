package org.enviro.ccae.review.web.dto;

import org.enviro.ccae.review.domain.DecisionType;

import java.math.BigDecimal;

public record SubmitReviewRequest(
        Long reportId,
        String reviewerEmail,
        DecisionType decision,
        BigDecimal overrideScore,
        String comments
) {}
