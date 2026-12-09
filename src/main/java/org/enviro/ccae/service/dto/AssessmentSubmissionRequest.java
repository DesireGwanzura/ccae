package org.enviro.ccae.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.enviro.ccae.submissions.domain.SourceType;

public record AssessmentSubmissionRequest(
    @NotBlank
    @Size(max = 100)
    String consumerSystem,

    @NotBlank
    @Size(max = 255)
    String externalCandidateReference,

    @NotBlank
    @Size(max = 255)
    String externalAssignmentReference,

    @NotBlank
    @Size(max = 255)
    String consumerSubmissionReference,

    @NotBlank
    @Size(max = 255)
    String idempotencyKey,

    @NotNull
    SourceType sourceType,

    @NotBlank
    @Size(max = 2048)
    String sourceLocator,

    @Size(max = 255)
    String sourceRevision,

    String sourceMetadata
) {}
