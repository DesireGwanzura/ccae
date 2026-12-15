package org.enviro.ccae.assessment.web;

import org.enviro.ccae.assessment.domain.AssessmentResult;
import org.enviro.ccae.assessment.service.AssessmentService;
import org.enviro.ccae.assessment.web.dto.AssessmentResponse;
import org.enviro.ccae.assessment.web.dto.EvaluateSubmissionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assessments")
public class AssessmentController {

    private final AssessmentService service;

    public AssessmentController(AssessmentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse evaluateExecution(@RequestBody EvaluateSubmissionRequest request) {
        AssessmentResult result = service.evaluateExecution(request);
        return AssessmentResponse.fromEntity(result);
    }

    @GetMapping("/{id}")
    public AssessmentResponse getAssessment(@PathVariable Long id) {
        return AssessmentResponse.fromEntity(service.getAssessment(id));
    }

    @GetMapping("/execution/{executionJobId}")
    public AssessmentResponse getAssessmentByExecutionJob(@PathVariable Long executionJobId) {
        return AssessmentResponse.fromEntity(service.getAssessmentByExecutionJob(executionJobId));
    }
}
