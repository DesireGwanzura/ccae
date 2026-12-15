package org.enviro.ccae.submission.service;

import org.enviro.ccae.assignment.service.AssignmentService;
import org.enviro.ccae.submission.domain.Submission;
import org.enviro.ccae.submission.domain.SubmissionType;
import org.enviro.ccae.submission.exception.InvalidSubmissionException;
import org.enviro.ccae.submission.exception.SubmissionNotFoundException;
import org.enviro.ccae.submission.repository.SubmissionRepository;
import org.enviro.ccae.submission.web.dto.CreateSubmissionRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentService assignmentService;
    private final FingerprintService fingerprintService;

    public SubmissionService(SubmissionRepository submissionRepository,
                             AssignmentService assignmentService,
                             FingerprintService fingerprintService) {
        this.submissionRepository = submissionRepository;
        this.assignmentService = assignmentService;
        this.fingerprintService = fingerprintService;
    }

    public Submission createSubmission(CreateSubmissionRequest request) {
        // 1. Verify assignment exists
        assignmentService.getAssignment(request.assignmentId());

        // 2. Basic URL/Location validation
        validateLocation(request.submissionType(), request.sourceLocation());

        // 3. Compute SHA-256 source fingerprint
        String fingerprint = fingerprintService.generateFingerprint(
                request.assignmentId() + ":" + request.candidateEmail() + ":" + request.sourceLocation()
        );

        Submission submission = new Submission(
                request.assignmentId(),
                request.candidateEmail(),
                request.submissionType(),
                request.sourceLocation(),
                fingerprint
        );

        return submissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public Submission getSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new SubmissionNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsForAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    private void validateLocation(SubmissionType type, String location) {
        if (location == null || location.isBlank()) {
            throw new InvalidSubmissionException("Source location cannot be empty");
        }
        if (type == SubmissionType.GITHUB_REPO && !location.startsWith("http")) {
            throw new InvalidSubmissionException("GitHub repository must be a valid URL");
        }
    }
}
