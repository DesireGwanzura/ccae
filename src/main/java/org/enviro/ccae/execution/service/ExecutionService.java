package org.enviro.ccae.execution.service;

import org.enviro.ccae.execution.domain.BuildToolType;
import org.enviro.ccae.execution.domain.ExecutionJob;
import org.enviro.ccae.execution.domain.ExecutionStatus;
import org.enviro.ccae.execution.exception.ExecutionJobNotFoundException;
import org.enviro.ccae.execution.repository.ExecutionJobRepository;
import org.enviro.ccae.submission.domain.Submission;
import org.enviro.ccae.submission.service.SubmissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class ExecutionService {

    private final ExecutionJobRepository executionJobRepository;
    private final SubmissionService submissionService;
    private final EnvironmentDetectorService environmentDetectorService;

    public ExecutionService(ExecutionJobRepository executionJobRepository,
                            SubmissionService submissionService,
                            EnvironmentDetectorService environmentDetectorService) {
        this.executionJobRepository = executionJobRepository;
        this.submissionService = submissionService;
        this.environmentDetectorService = environmentDetectorService;
    }

    public ExecutionJob triggerExecution(Long submissionId) {
        Submission submission = submissionService.getSubmission(submissionId);
        BuildToolType buildTool = environmentDetectorService.detectBuildTool(submission.getSourceLocation());

        ExecutionJob job = new ExecutionJob(submission.getId(), buildTool, 21);
        return executionJobRepository.save(job);
    }

    public ExecutionJob updateJobStatus(Long jobId, ExecutionStatus status, String buildOutput, Integer exitCode) {
        ExecutionJob job = getExecutionJob(jobId);
        job.setStatus(status);
        if (buildOutput != null) {
            job.setBuildOutput(buildOutput);
        }
        if (exitCode != null) {
            job.setExitCode(exitCode);
        }
        if (status == ExecutionStatus.BUILDING && job.getStartedAt() == null) {
            job.setStartedAt(OffsetDateTime.now());
        }
        if (status == ExecutionStatus.SUCCESS || status == ExecutionStatus.FAILED || status == ExecutionStatus.TIMED_OUT) {
            job.setCompletedAt(OffsetDateTime.now());
        }
        return executionJobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public ExecutionJob getExecutionJob(Long id) {
        return executionJobRepository.findById(id)
                .orElseThrow(() -> new ExecutionJobNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ExecutionJob> getJobsForSubmission(Long submissionId) {
        return executionJobRepository.findBySubmissionId(submissionId);
    }
}
