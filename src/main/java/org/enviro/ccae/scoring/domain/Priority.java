package org.enviro.ccae.scoring.domain;

import java.math.BigDecimal;

public enum Priority {
    P1(5),
    P2(4),
    P3(3),
    P4(2),
    P5(1);

    private final BigDecimal weight;

    Priority(int weight) {
        this.weight = BigDecimal.valueOf(weight);
    }

    public BigDecimal weight() {
        return weight;
    }
}
