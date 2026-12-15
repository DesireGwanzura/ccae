package org.enviro.ccae.reporting.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "assessment_reports", schema = "ccae")
public class AssessmentReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_result_id", nullable = false)
    private Long assessmentResultId;

    @Column(name = "report_reference", nullable = false, unique = true)
    private String reportReference;

    @Column(name = "candidate_email", nullable = false)
    private String candidateEmail;

    @Column(name = "overall_status", nullable = false)
    private String overallStatus;

    @Column(name = "summary_notes", columnDefinition = "TEXT")
    private String summaryNotes;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private OffsetDateTime generatedAt = OffsetDateTime.now();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "report_id", nullable = false)
    private List<FindingEvidence> findings = new ArrayList<>();

    public AssessmentReport() {}

    public AssessmentReport(Long assessmentResultId, String reportReference, String candidateEmail, String overallStatus, String summaryNotes) {
        this.assessmentResultId = assessmentResultId;
        this.reportReference = reportReference;
        this.candidateEmail = candidateEmail;
        this.overallStatus = overallStatus;
        this.summaryNotes = summaryNotes;
    }

    public void addFinding(FindingEvidence evidence) {
        this.findings.add(evidence);
    }

    public Long getId() { return id; }
    public Long getAssessmentResultId() { return assessmentResultId; }
    public String getReportReference() { return reportReference; }
    public String getCandidateEmail() { return candidateEmail; }
    public String getOverallStatus() { return overallStatus; }
    public String getSummaryNotes() { return summaryNotes; }
    public OffsetDateTime getGeneratedAt() { return generatedAt; }
    public List<FindingEvidence> getFindings() { return findings; }
}
