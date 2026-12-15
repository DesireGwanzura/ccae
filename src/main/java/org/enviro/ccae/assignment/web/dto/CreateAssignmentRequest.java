package org.enviro.ccae.assignment.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record CreateAssignmentRequest(
        String title,
        String description,
        List<RubricItemDto> rubric
) {
    public record RubricItemDto(
            String category,
            String criterion,
            Integer maxScore,
            BigDecimal weight
    ) {}
}
