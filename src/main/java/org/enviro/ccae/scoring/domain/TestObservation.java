package org.enviro.ccae.scoring.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record TestObservation(
    String testId,
    Priority priority,
    boolean included,
    boolean critical,
    BigDecimal criticalMinimumPercentage,
    ObservationStatus status,
    BigDecimal percentage
) {
    public TestObservation {
        Objects.requireNonNull(testId, "testId must not be null");
        Objects.requireNonNull(priority, "priority must not be null");
        Objects.requireNonNull(status, "status must not be null");
        if (percentage != null && (percentage.signum() < 0 || percentage.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("percentage must be between 0 and 100");
        }
        if (status == ObservationStatus.ASSESSED && percentage == null) {
            throw new IllegalArgumentException("assessed observations require a percentage");
        }
        if (critical && criticalMinimumPercentage == null) {
            throw new IllegalArgumentException("critical observations require a gate threshold");
        }
    }

    public boolean isEligibleForScoring() {
        return included && status == ObservationStatus.ASSESSED;
    }

    public boolean hasFailedCriticalGate() {
        return critical && status == ObservationStatus.ASSESSED && percentage.compareTo(criticalMinimumPercentage) < 0;
    }
}
