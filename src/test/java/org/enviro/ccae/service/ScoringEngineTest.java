package org.enviro.ccae.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.enviro.ccae.scoring.domain.ObservationStatus;
import org.enviro.ccae.scoring.domain.Priority;
import org.enviro.ccae.scoring.domain.RequirementObservation;
import org.enviro.ccae.scoring.domain.TestObservation;
import org.junit.jupiter.api.Test;

class ScoringEngineTest {

    private final ScoringEngine scoringEngine = new ScoringEngine();

    @Test
    void calculatesPriorityWeightedScoreWithoutRoundingIntermediateValues() {
        var api = requirement("api", Priority.P1, test("get", Priority.P1, 100), test("post", Priority.P3, 50));
        var ui = requirement("ui", Priority.P5, test("screen", Priority.P1, 80));

        var calculation = scoringEngine.calculate(List.of(api, ui));

        assertThat(calculation.overallPercentage()).hasValueSatisfying(score ->
            assertThat(score).isEqualByComparingTo("81.04166666666666666666666666666667")
        );
        assertThat(calculation.incomplete()).isFalse();
    }

    @Test
    void excludesUnassessedAndInfrastructureResultsInsteadOfTreatingThemAsFailures() {
        var requirement = new RequirementObservation(
            "persistence",
            Priority.P1,
            true,
            List.of(
                test("valid", Priority.P1, 100),
                new TestObservation("unknown", Priority.P1, true, false, null, ObservationStatus.UNASSESSED, null),
                new TestObservation("worker", Priority.P1, true, false, null, ObservationStatus.INFRASTRUCTURE_FAILURE, null)
            )
        );

        var calculation = scoringEngine.calculate(List.of(requirement));

        assertThat(calculation.overallPercentage()).contains(new BigDecimal("100"));
        assertThat(calculation.incomplete()).isFalse();
    }

    @Test
    void preservesCriticalFailureAlongsideHighNumericalScore() {
        var requirement = new RequirementObservation(
            "security",
            Priority.P1,
            true,
            List.of(
                new TestObservation("authorization", Priority.P5, true, true, new BigDecimal("100"), ObservationStatus.ASSESSED, BigDecimal.ZERO),
                test("functional", Priority.P1, 100)
            )
        );

        var calculation = scoringEngine.calculate(List.of(requirement));

        assertThat(calculation.overallPercentage()).contains(new BigDecimal("83.33333333333333333333333333333333"));
        assertThat(calculation.failedCriticalTestIds()).containsExactly("authorization");
    }

    private RequirementObservation requirement(String id, Priority priority, TestObservation... tests) {
        return new RequirementObservation(id, priority, true, List.of(tests));
    }

    private TestObservation test(String id, Priority priority, int percentage) {
        return new TestObservation(id, priority, true, false, null, ObservationStatus.ASSESSED, BigDecimal.valueOf(percentage));
    }
}
