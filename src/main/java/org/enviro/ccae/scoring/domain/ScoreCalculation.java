package org.enviro.ccae.scoring.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public record ScoreCalculation(
    Optional<BigDecimal> overallPercentage,
    List<RequirementScore> requirements,
    List<String> failedCriticalTestIds,
    boolean incomplete
) {}
