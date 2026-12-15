package org.enviro.ccae.review.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "review_decisions", schema = "ccae")
public class ReviewDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false)
    private Long reportId;

    @Column(name = "reviewer_email", nullable = false)
    private String reviewerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DecisionType decision;

    @Column(name = "override_score", precision = 5, scale = 2)
    private BigDecimal overrideScore;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comments;

    @Column(name = "reviewed_at", nullable = false, updatable = false)
    private OffsetDateTime reviewedAt = OffsetDateTime.now();

    public ReviewDecision() {}

    public ReviewDecision(Long reportId, String reviewerEmail, DecisionType decision, BigDecimal overrideScore, String comments) {
        this.reportId = reportId;
        this.reviewerEmail = reviewerEmail;
        this.decision = decision;
        this.overrideScore = overrideScore;
        this.comments = comments;
    }

    public Long getId() { return id; }
    public Long getReportId() { return reportId; }
    public String getReviewerEmail() { return reviewerEmail; }
    public DecisionType getDecision() { return decision; }
    public BigDecimal getOverrideScore() { return overrideScore; }
    public String getComments() { return comments; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
}
