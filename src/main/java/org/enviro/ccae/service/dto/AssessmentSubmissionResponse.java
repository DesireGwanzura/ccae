package org.enviro.ccae.service.dto;

import java.time.Instant;
import java.util.UUID;
import org.enviro.ccae.assessments.domain.AssessmentStatus;

public record AssessmentSubmissionResponse(
    UUID assessmentId,
    AssessmentStatus status,
    Instant receivedAt,
    boolean replayed
) {}
