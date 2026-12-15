package org.enviro.ccae.execution.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "execution_jobs", schema = "ccae")
public class ExecutionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "submission_id", nullable = false)
    private Long submissionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "build_tool", nullable = false)
    private BuildToolType buildTool;

    @Column(name = "target_java_version", nullable = false)
    private Integer targetJavaVersion = 21;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExecutionStatus status = ExecutionStatus.QUEUED;

    @Column(name = "timeout_seconds", nullable = false)
    private Integer timeoutSeconds = 300;

    @Column(name = "max_memory_mb", nullable = false)
    private Integer maxMemoryMb = 1024;

    @Column(name = "build_output", columnDefinition = "TEXT")
    private String buildOutput;

    @Column(name = "exit_code")
    private Integer exitCode;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public ExecutionJob() {}

    public ExecutionJob(Long submissionId, BuildToolType buildTool, Integer targetJavaVersion) {
        this.submissionId = submissionId;
        this.buildTool = buildTool;
        this.targetJavaVersion = targetJavaVersion;
    }

    public Long getId() { return id; }
    public Long getSubmissionId() { return submissionId; }
    public BuildToolType getBuildTool() { return buildTool; }
    public void setBuildTool(BuildToolType buildTool) { this.buildTool = buildTool; }
    public Integer getTargetJavaVersion() { return targetJavaVersion; }
    public ExecutionStatus getStatus() { return status; }
    public void setStatus(ExecutionStatus status) { this.status = status; }
    public Integer getTimeoutSeconds() { return timeoutSeconds; }
    public Integer getMaxMemoryMb() { return maxMemoryMb; }
    public String getBuildOutput() { return buildOutput; }
    public void setBuildOutput(String buildOutput) { this.buildOutput = buildOutput; }
    public Integer getExitCode() { return exitCode; }
    public void setExitCode(Integer exitCode) { this.exitCode = exitCode; }
    public OffsetDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(OffsetDateTime startedAt) { this.startedAt = startedAt; }
    public OffsetDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
