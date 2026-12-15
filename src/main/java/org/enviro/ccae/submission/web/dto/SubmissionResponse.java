package org.enviro.ccae.submission.web.dto;

import org.enviro.ccae.submission.domain.Submission;
import org.enviro.ccae.submission.domain.SubmissionStatus;
import org.enviro.ccae.submission.domain.SubmissionType;

import java.time.OffsetDateTime;

public record SubmissionResponse(
        Long id,
        Long assignmentId,
        String candidateEmail,
        SubmissionType submissionType,
        String sourceLocation,
        String sourceFingerprint,
        SubmissionStatus status,
        OffsetDateTime submittedAt
) {
    public static SubmissionResponse fromEntity(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getAssignmentId(),
                submission.getCandidateEmail(),
                submission.getSubmissionType(),
                submission.getSourceLocation(),
                submission.getSourceFingerprint(),
                submission.getStatus(),
                submission.getSubmittedAt()
        );
    }
}
