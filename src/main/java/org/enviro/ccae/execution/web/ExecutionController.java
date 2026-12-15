package org.enviro.ccae.execution.web;

import org.enviro.ccae.execution.domain.ExecutionJob;
import org.enviro.ccae.execution.service.ExecutionService;
import org.enviro.ccae.execution.web.dto.ExecutionJobResponse;
import org.enviro.ccae.execution.web.dto.TriggerExecutionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/executions")
public class ExecutionController {

    private final ExecutionService service;

    public ExecutionController(ExecutionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExecutionJobResponse triggerExecution(@RequestBody TriggerExecutionRequest request) {
        ExecutionJob job = service.triggerExecution(request.submissionId());
        return ExecutionJobResponse.fromEntity(job);
    }

    @GetMapping("/{id}")
    public ExecutionJobResponse getExecutionJob(@PathVariable Long id) {
        return ExecutionJobResponse.fromEntity(service.getExecutionJob(id));
    }

    @GetMapping("/submission/{submissionId}")
    public List<ExecutionJobResponse> getJobsForSubmission(@PathVariable Long submissionId) {
        return service.getJobsForSubmission(submissionId).stream()
                .map(ExecutionJobResponse::fromEntity)
                .toList();
    }
}
