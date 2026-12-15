package org.enviro.ccae.reporting.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "finding_evidences", schema = "ccae")
public class FindingEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeverityLevel severity;

    @Column(nullable = false)
    private String category;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "file_path", length = 512)
    private String filePath;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(columnDefinition = "TEXT")
    private String snippet;

    public FindingEvidence() {}

    public FindingEvidence(SeverityLevel severity, String category, String description, String filePath, Integer lineNumber, String snippet) {
        this.severity = severity;
        this.category = category;
        this.description = description;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.snippet = snippet;
    }

    public Long getId() { return id; }
    public SeverityLevel getSeverity() { return severity; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getFilePath() { return filePath; }
    public Integer getLineNumber() { return lineNumber; }
    public String getSnippet() { return snippet; }
}
