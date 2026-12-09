package org.enviro.ccae.scoring.domain;

import java.util.List;
import java.util.Objects;

public record RequirementObservation(String requirementId, Priority priority, boolean included, List<TestObservation> tests) {
    public RequirementObservation {
        Objects.requireNonNull(requirementId, "requirementId must not be null");
        Objects.requireNonNull(priority, "priority must not be null");
        tests = List.copyOf(tests);
    }
}
