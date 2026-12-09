package org.enviro.ccae.service;

import java.util.Objects;
import org.enviro.ccae.assessments.domain.Assessment;
import org.enviro.ccae.common.exception.ResourceConflictException;
import org.enviro.ccae.repository.AssessmentRepository;
import org.enviro.ccae.repository.SubmissionRepository;
import org.enviro.ccae.service.dto.AssessmentSubmissionRequest;
import org.enviro.ccae.service.dto.AssessmentSubmissionResponse;
import org.enviro.ccae.submissions.domain.Submission;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AssessmentIntakeService {

    private final AssessmentRepository assessmentRepository;
    private final SubmissionRepository submissionRepository;

    public AssessmentIntakeService(
        AssessmentRepository assessmentRepository,
        SubmissionRepository submissionRepository
    ) {
        this.assessmentRepository = assessmentRepository;
        this.submissionRepository = submissionRepository;
    }

    public AssessmentSubmissionResponse accept(AssessmentSubmissionRequest request) {
        var existingByKey = submissionRepository.findByConsumerSystemAndIdempotencyKey(
            request.consumerSystem(),
            request.idempotencyKey()
        );

        if (existingByKey.isPresent()) {
            Submission existing = existingByKey.orElseThrow();

            if (!matches(existing, request)) {
                throw new ResourceConflictException(
                    "The idempotency key has already been used with a different submission payload."
                );
            }

            return response(existing.getAssessment(), true);
        }

        var existingByReference = submissionRepository.findByConsumerSystemAndConsumerSubmissionReference(
            request.consumerSystem(),
            request.consumerSubmissionReference()
        );

        if (existingByReference.isPresent()) {
            throw new ResourceConflictException(
                "The consumer submission reference has already been used."
            );
        }

        Assessment assessment = new Assessment();
        assessment.setConsumerSystem(request.consumerSystem());
        assessment.setExternalCandidateReference(request.externalCandidateReference());
        assessment.setExternalAssignmentReference(request.externalAssignmentReference());

        assessment = assessmentRepository.save(assessment);

        Submission submission = new Submission();
        submission.setAssessment(assessment);
        submission.setConsumerSystem(request.consumerSystem());
        submission.setConsumerSubmissionReference(request.consumerSubmissionReference());
        submission.setIdempotencyKey(request.idempotencyKey());
        submission.setSourceType(request.sourceType());
        submission.setSourceLocator(request.sourceLocator());
        submission.setSourceRevision(request.sourceRevision());
        submission.setSourceMetadata(request.sourceMetadata());

        submissionRepository.save(submission);

        return response(assessment, false);
    }

    private boolean matches(Submission existing, AssessmentSubmissionRequest request) {
        Assessment assessment = existing.getAssessment();

        return Objects.equals(assessment.getExternalCandidateReference(), request.externalCandidateReference())
            && Objects.equals(assessment.getExternalAssignmentReference(), request.externalAssignmentReference())
            && Objects.equals(existing.getConsumerSubmissionReference(), request.consumerSubmissionReference())
            && existing.getSourceType() == request.sourceType()
            && Objects.equals(existing.getSourceLocator(), request.sourceLocator())
            && Objects.equals(existing.getSourceRevision(), request.sourceRevision())
            && Objects.equals(existing.getSourceMetadata(), request.sourceMetadata());
    }

    private AssessmentSubmissionResponse response(Assessment assessment, boolean replayed) {
        return new AssessmentSubmissionResponse(
            assessment.getId(),
            assessment.getStatus(),
            assessment.getReceivedAt(),
            replayed
        );
    }
}
