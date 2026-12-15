package org.enviro.ccae.webhook.controller;

import org.enviro.ccae.execution.domain.ExecutionJob;
import org.enviro.ccae.execution.service.ExecutionService;
import org.enviro.ccae.execution.web.dto.ExecutionJobResponse;
import org.enviro.ccae.submission.domain.Submission;
import org.enviro.ccae.submission.domain.SubmissionType;
import org.enviro.ccae.submission.service.SubmissionService;
import org.enviro.ccae.submission.web.dto.CreateSubmissionRequest;
import org.enviro.ccae.submission.web.dto.SubmissionResponse;
import org.enviro.ccae.webhook.dto.GitHubPushPayload;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhooks")
public class GitHubWebhookController {

    private final SubmissionService submissionService;
    private final ExecutionService executionService;

    public GitHubWebhookController(SubmissionService submissionService, ExecutionService executionService) {
        this.submissionService = submissionService;
        this.executionService = executionService;
    }

    @PostMapping("/github/{assignmentId}")
    public ResponseEntity<Map<String, Object>> handleGitHubWebhook(
            @PathVariable Long assignmentId,
            @RequestBody GitHubPushPayload payload,
            @RequestHeader(value = "X-GitHub-Event", defaultValue = "push") String eventType
    ) {
        if (!"push".equalsIgnoreCase(eventType)) {
            return ResponseEntity.ok(Map.of("message", "Ignored non-push event: " + eventType));
        }

        String candidateEmail = (payload.pusher() != null && payload.pusher().email() != null)
                ? payload.pusher().email()
                : "github-webhook@enviro365.co.za";

        String cloneUrl = (payload.repository() != null && payload.repository().cloneUrl() != null)
                ? payload.repository().cloneUrl()
                : "https://github.com/example/java-clean-code-solution.git";

        // Auto-create Submission (Stage 3)
        CreateSubmissionRequest subReq = new CreateSubmissionRequest(
                assignmentId,
                candidateEmail,
                SubmissionType.GITHUB_REPO,
                cloneUrl
        );
        Submission submission = submissionService.createSubmission(subReq);
        SubmissionResponse submissionDto = SubmissionResponse.fromEntity(submission);

        // Auto-trigger Execution Job (Stage 4)
        ExecutionJob executionJob = executionService.triggerExecution(submission.getId());
        ExecutionJobResponse executionDto = ExecutionJobResponse.fromEntity(executionJob);

        Map<String, Object> responseBody = Map.of(
                "status", "PROCESSED",
                "submissionId", submissionDto.id(),
                "executionJobId", executionDto.id(),
                "fingerprint", submissionDto.sourceFingerprint(),
                "candidateEmail", candidateEmail
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
    }
}
