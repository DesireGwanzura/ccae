package org.enviro.ccae.submission.web;

import org.enviro.ccae.submission.domain.Submission;
import org.enviro.ccae.submission.service.SubmissionService;
import org.enviro.ccae.submission.web.dto.CreateSubmissionRequest;
import org.enviro.ccae.submission.web.dto.SubmissionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController {

    private final SubmissionService service;

    public SubmissionController(SubmissionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse createSubmission(@RequestBody CreateSubmissionRequest request) {
        Submission submission = service.createSubmission(request);
        return SubmissionResponse.fromEntity(submission);
    }

    @GetMapping("/{id}")
    public SubmissionResponse getSubmission(@PathVariable Long id) {
        return SubmissionResponse.fromEntity(service.getSubmission(id));
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<SubmissionResponse> getSubmissionsForAssignment(@PathVariable Long assignmentId) {
        return service.getSubmissionsForAssignment(assignmentId).stream()
                .map(SubmissionResponse::fromEntity)
                .toList();
    }
}
