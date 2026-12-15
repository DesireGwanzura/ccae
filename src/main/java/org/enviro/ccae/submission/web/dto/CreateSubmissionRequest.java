package org.enviro.ccae.submission.web.dto;

import org.enviro.ccae.submission.domain.SubmissionType;

public record CreateSubmissionRequest(
        Long assignmentId,
        String candidateEmail,
        SubmissionType submissionType,
        String sourceLocation
) {}
