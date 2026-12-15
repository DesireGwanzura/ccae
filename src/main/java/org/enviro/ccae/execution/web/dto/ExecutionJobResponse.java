package org.enviro.ccae.execution.web.dto;

import org.enviro.ccae.execution.domain.BuildToolType;
import org.enviro.ccae.execution.domain.ExecutionJob;
import org.enviro.ccae.execution.domain.ExecutionStatus;

import java.time.OffsetDateTime;

public record ExecutionJobResponse(
        Long id,
        Long submissionId,
        BuildToolType buildTool,
        Integer targetJavaVersion,
        ExecutionStatus status,
        Integer timeoutSeconds,
        Integer maxMemoryMb,
        String buildOutput,
        Integer exitCode,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        OffsetDateTime createdAt
) {
    public static ExecutionJobResponse fromEntity(ExecutionJob job) {
        return new ExecutionJobResponse(
                job.getId(),
                job.getSubmissionId(),
                job.getBuildTool(),
                job.getTargetJavaVersion(),
                job.getStatus(),
                job.getTimeoutSeconds(),
                job.getMaxMemoryMb(),
                job.getBuildOutput(),
                job.getExitCode(),
                job.getStartedAt(),
                job.getCompletedAt(),
                job.getCreatedAt()
        );
    }
}
