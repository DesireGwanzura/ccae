package org.enviro.ccae.assessment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assessment_results", schema = "ccae")
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "execution_job_id", nullable = false)
    private Long executionJobId;

    @Column(name = "total_tests", nullable = false)
    private Integer totalTests = 0;

    @Column(name = "passed_tests", nullable = false)
    private Integer passedTests = 0;

    @Column(name = "failed_tests", nullable = false)
    private Integer failedTests = 0;

    @Column(name = "skipped_tests", nullable = false)
    private Integer skippedTests = 0;

    @Column(name = "protected_tests_passed", nullable = false)
    private Boolean protectedTestsPassed = false;

    @Column(name = "quality_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal qualityScore = BigDecimal.ZERO;

    @Column(name = "final_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalScore = BigDecimal.ZERO;

    @Column(name = "feedback_summary", columnDefinition = "TEXT")
    private String feedbackSummary;

    @Column(name = "assessed_at", nullable = false, updatable = false)
    private OffsetDateTime assessedAt = OffsetDateTime.now();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "assessment_result_id", nullable = false)
    private List<RubricScore> rubricScores = new ArrayList<>();

    public AssessmentResult() {}

    public AssessmentResult(Long executionJobId, Integer totalTests, Integer passedTests, Integer failedTests, Integer skippedTests, Boolean protectedTestsPassed, BigDecimal qualityScore, BigDecimal finalScore, String feedbackSummary) {
        this.executionJobId = executionJobId;
        this.totalTests = totalTests;
        this.passedTests = passedTests;
        this.failedTests = failedTests;
        this.skippedTests = skippedTests;
        this.protectedTestsPassed = protectedTestsPassed;
        this.qualityScore = qualityScore;
        this.finalScore = finalScore;
        this.feedbackSummary = feedbackSummary;
    }

    public void addRubricScore(RubricScore score) {
        this.rubricScores.add(score);
    }

    public Long getId() { return id; }
    public Long getExecutionJobId() { return executionJobId; }
    public Integer getTotalTests() { return totalTests; }
    public Integer getPassedTests() { return passedTests; }
    public Integer getFailedTests() { return failedTests; }
    public Integer getSkippedTests() { return skippedTests; }
    public Boolean getProtectedTestsPassed() { return protectedTestsPassed; }
    public BigDecimal getQualityScore() { return qualityScore; }
    public BigDecimal getFinalScore() { return finalScore; }
    public String getFeedbackSummary() { return feedbackSummary; }
    public OffsetDateTime getAssessedAt() { return assessedAt; }
    public List<RubricScore> getRubricScores() { return rubricScores; }
}
