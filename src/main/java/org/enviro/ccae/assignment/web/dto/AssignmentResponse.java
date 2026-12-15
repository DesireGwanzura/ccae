package org.enviro.ccae.assignment.web.dto;

import org.enviro.ccae.assignment.domain.Assignment;
import org.enviro.ccae.assignment.domain.AssignmentStatus;

import java.time.OffsetDateTime;
import java.util.List;

public record AssignmentResponse(
        Long id,
        String title,
        String description,
        Integer version,
        AssignmentStatus status,
        OffsetDateTime createdAt,
        List<RubricItemDto> rubric
) {
    public record RubricItemDto(
            Long id,
            String category,
            String criterion,
            Integer maxScore,
            java.math.BigDecimal weight
    ) {}

    public static AssignmentResponse fromEntity(Assignment assignment) {
        var rubricDtos = assignment.getRubric().stream()
                .map(r -> new RubricItemDto(r.getId(), r.getCategory(), r.getCriterion(), r.getMaxScore(), r.getWeight()))
                .toList();

        return new AssignmentResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getVersion(),
                assignment.getStatus(),
                assignment.getCreatedAt(),
                rubricDtos
        );
    }
}
