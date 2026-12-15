package org.enviro.ccae.submission.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "submissions", schema = "ccae")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "candidate_email", nullable = false)
    private String candidateEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "submission_type", nullable = false)
    private SubmissionType submissionType;

    @Column(name = "source_location", nullable = false, length = 1024)
    private String sourceLocation;

    @Column(name = "source_fingerprint", nullable = false, length = 64)
    private String sourceFingerprint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status = SubmissionStatus.PENDING;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private OffsetDateTime submittedAt = OffsetDateTime.now();

    public Submission() {}

    public Submission(Long assignmentId, String candidateEmail, SubmissionType submissionType, String sourceLocation, String sourceFingerprint) {
        this.assignmentId = assignmentId;
        this.candidateEmail = candidateEmail;
        this.submissionType = submissionType;
        this.sourceLocation = sourceLocation;
        this.sourceFingerprint = sourceFingerprint;
    }

    public Long getId() { return id; }
    public Long getAssignmentId() { return assignmentId; }
    public String getCandidateEmail() { return candidateEmail; }
    public SubmissionType getSubmissionType() { return submissionType; }
    public String getSourceLocation() { return sourceLocation; }
    public String getSourceFingerprint() { return sourceFingerprint; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
}
