package org.enviro.ccae.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;
import org.enviro.ccae.assessments.domain.Assessment;
import org.enviro.ccae.common.exception.ResourceConflictException;
import org.enviro.ccae.repository.AssessmentRepository;
import org.enviro.ccae.repository.SubmissionRepository;
import org.enviro.ccae.service.dto.AssessmentSubmissionRequest;
import org.enviro.ccae.submissions.domain.SourceType;
import org.enviro.ccae.submissions.domain.Submission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssessmentIntakeServiceTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @InjectMocks
    private AssessmentIntakeService assessmentIntakeService;

    private AssessmentSubmissionRequest request;

    @BeforeEach
    void setUp() {
        request = new AssessmentSubmissionRequest(
            "etalente",
            "candidate-123",
            "assignment-456",
            "submission-789",
            "idempotency-001",
            SourceType.GITHUB,
            "https://github.com/example/repository",
            "main",
            "{\"branch\":\"main\"}"
        );
    }

    @Test
    void shouldCreateAssessmentAndSubmissionForNewRequest() {
        when(submissionRepository.findByConsumerSystemAndIdempotencyKey(
            request.consumerSystem(),
            request.idempotencyKey()
        )).thenReturn(Optional.empty());

        when(submissionRepository.findByConsumerSystemAndConsumerSubmissionReference(
            request.consumerSystem(),
            request.consumerSubmissionReference()
        )).thenReturn(Optional.empty());

        when(assessmentRepository.save(any(Assessment.class))).thenAnswer(invocation -> {
            Assessment assessment = invocation.getArgument(0);
            assessment.setId(UUID.randomUUID());
            return assessment;
        });

        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = assessmentIntakeService.accept(request);

        assertThat(response.assessmentId()).isNotNull();
        assertThat(response.replayed()).isFalse();

        verify(assessmentRepository).save(any(Assessment.class));
        verify(submissionRepository).save(any(Submission.class));
    }

    @Test
    void shouldReturnExistingAssessmentForIdenticalRetry() {
        Assessment assessment = new Assessment();
        assessment.setId(UUID.randomUUID());

        Submission existing = submissionFor(request, assessment);

        when(submissionRepository.findByConsumerSystemAndIdempotencyKey(
            request.consumerSystem(),
            request.idempotencyKey()
        )).thenReturn(Optional.of(existing));

        var response = assessmentIntakeService.accept(request);

        assertThat(response.assessmentId()).isEqualTo(assessment.getId());
        assertThat(response.replayed()).isTrue();

        verifyNoInteractions(assessmentRepository);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void shouldRejectIdempotencyKeyReusedWithDifferentPayload() {
        Assessment assessment = new Assessment();
        assessment.setId(UUID.randomUUID());

        Submission existing = submissionFor(request, assessment);

        AssessmentSubmissionRequest changedRequest = new AssessmentSubmissionRequest(
            request.consumerSystem(),
            request.externalCandidateReference(),
            request.externalAssignmentReference(),
            request.consumerSubmissionReference(),
            request.idempotencyKey(),
            request.sourceType(),
            "https://github.com/example/another-repository",
            request.sourceRevision(),
            request.sourceMetadata()
        );

        when(submissionRepository.findByConsumerSystemAndIdempotencyKey(
            request.consumerSystem(),
            request.idempotencyKey()
        )).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> assessmentIntakeService.accept(changedRequest))
            .isInstanceOf(ResourceConflictException.class)
            .hasMessageContaining("different submission payload");

        verifyNoInteractions(assessmentRepository);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    @Test
    void shouldRejectDuplicateConsumerSubmissionReference() {
        Assessment assessment = new Assessment();
        assessment.setId(UUID.randomUUID());

        Submission existing = submissionFor(request, assessment);

        AssessmentSubmissionRequest changedKeyRequest = new AssessmentSubmissionRequest(
            request.consumerSystem(),
            request.externalCandidateReference(),
            request.externalAssignmentReference(),
            request.consumerSubmissionReference(),
            "different-idempotency-key",
            request.sourceType(),
            request.sourceLocator(),
            request.sourceRevision(),
            request.sourceMetadata()
        );

        when(submissionRepository.findByConsumerSystemAndIdempotencyKey(
            changedKeyRequest.consumerSystem(),
            changedKeyRequest.idempotencyKey()
        )).thenReturn(Optional.empty());

        when(submissionRepository.findByConsumerSystemAndConsumerSubmissionReference(
            changedKeyRequest.consumerSystem(),
            changedKeyRequest.consumerSubmissionReference()
        )).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> assessmentIntakeService.accept(changedKeyRequest))
            .isInstanceOf(ResourceConflictException.class)
            .hasMessageContaining("already been used");

        verifyNoInteractions(assessmentRepository);
        verify(submissionRepository, never()).save(any(Submission.class));
    }

    private Submission submissionFor(AssessmentSubmissionRequest request, Assessment assessment) {
        assessment.setConsumerSystem(request.consumerSystem());
        assessment.setExternalCandidateReference(request.externalCandidateReference());
        assessment.setExternalAssignmentReference(request.externalAssignmentReference());

        Submission submission = new Submission();
        submission.setAssessment(assessment);
        submission.setConsumerSystem(request.consumerSystem());
        submission.setConsumerSubmissionReference(request.consumerSubmissionReference());
        submission.setIdempotencyKey(request.idempotencyKey());
        submission.setSourceType(request.sourceType());
        submission.setSourceLocator(request.sourceLocator());
        submission.setSourceRevision(request.sourceRevision());
        submission.setSourceMetadata(request.sourceMetadata());
        return submission;
    }
}
