package org.enviro.ccae.assessments.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.io.Serial;
import java.time.Instant;
import java.util.UUID;
import org.enviro.ccae.domain.AbstractAuditingEntity;

@Entity
@Table(name = "assessments")
public class Assessment extends AbstractAuditingEntity<UUID> {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "consumer_system", nullable = false, length = 100)
    private String consumerSystem;

    @Column(name = "external_candidate_reference", nullable = false, length = 255)
    private String externalCandidateReference;

    @Column(name = "external_assignment_reference", nullable = false, length = 255)
    private String externalAssignmentReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AssessmentStatus status = AssessmentStatus.RECEIVED;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    @Override
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getConsumerSystem() {
        return consumerSystem;
    }

    public void setConsumerSystem(String consumerSystem) {
        this.consumerSystem = consumerSystem;
    }

    public String getExternalCandidateReference() {
        return externalCandidateReference;
    }

    public void setExternalCandidateReference(String externalCandidateReference) {
        this.externalCandidateReference = externalCandidateReference;
    }

    public String getExternalAssignmentReference() {
        return externalAssignmentReference;
    }

    public void setExternalAssignmentReference(String externalAssignmentReference) {
        this.externalAssignmentReference = externalAssignmentReference;
    }

    public AssessmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssessmentStatus status) {
        this.status = status;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Long getVersion() {
        return version;
    }
}
