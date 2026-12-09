package org.enviro.ccae.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.enviro.ccae.scoring.domain.RequirementObservation;
import org.enviro.ccae.scoring.domain.RequirementScore;
import org.enviro.ccae.scoring.domain.ScoreCalculation;

/** Calculates scores from immutable observations; it does not execute or verify candidate code. */
public final class ScoringEngine {

    private static final MathContext CALCULATION_CONTEXT = MathContext.DECIMAL128;

    public ScoreCalculation calculate(List<RequirementObservation> requirements) {
        List<RequirementScore> requirementScores = new ArrayList<>();
        List<String> failedCriticalTestIds = new ArrayList<>();
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominator = BigDecimal.ZERO;
        boolean incomplete = false;

        for (RequirementObservation requirement : requirements) {
            Optional<BigDecimal> score = calculateRequirementScore(requirement);
            requirementScores.add(new RequirementScore(requirement.requirementId(), requirement.included(), score));
            if (requirement.included() && score.isEmpty()) {
                incomplete = true;
            }
            if (requirement.included() && score.isPresent()) {
                numerator = numerator.add(score.get().multiply(requirement.priority().weight()));
                denominator = denominator.add(requirement.priority().weight());
            }
            requirement.tests().stream().filter(test -> test.included() && test.hasFailedCriticalGate())
                .map(test -> test.testId()).forEach(failedCriticalTestIds::add);
        }

        Optional<BigDecimal> overall = denominator.signum() == 0
            ? Optional.empty()
            : Optional.of(numerator.divide(denominator, CALCULATION_CONTEXT));
        return new ScoreCalculation(overall, List.copyOf(requirementScores), List.copyOf(failedCriticalTestIds), incomplete);
    }

    private Optional<BigDecimal> calculateRequirementScore(RequirementObservation requirement) {
        if (!requirement.included()) {
            return Optional.empty();
        }
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominator = BigDecimal.ZERO;
        for (var test : requirement.tests()) {
            if (test.isEligibleForScoring()) {
                numerator = numerator.add(test.percentage().multiply(test.priority().weight()));
                denominator = denominator.add(test.priority().weight());
            }
        }
        return denominator.signum() == 0 ? Optional.empty() : Optional.of(numerator.divide(denominator, CALCULATION_CONTEXT));
    }
}
