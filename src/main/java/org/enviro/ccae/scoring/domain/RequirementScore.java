package org.enviro.ccae.scoring.domain;

import java.math.BigDecimal;
import java.util.Optional;

public record RequirementScore(String requirementId, boolean included, Optional<BigDecimal> percentage) {}
