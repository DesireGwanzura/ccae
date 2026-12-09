package org.enviro.ccae.web.rest;

import jakarta.validation.Valid;
import org.enviro.ccae.service.AssessmentIntakeService;
import org.enviro.ccae.service.dto.AssessmentSubmissionRequest;
import org.enviro.ccae.service.dto.AssessmentSubmissionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentIntakeResource {

    private final AssessmentIntakeService assessmentIntakeService;

    public AssessmentIntakeResource(AssessmentIntakeService assessmentIntakeService) {
        this.assessmentIntakeService = assessmentIntakeService;
    }

    @PostMapping("/submissions")
    public ResponseEntity<AssessmentSubmissionResponse> submit(
        @Valid @RequestBody AssessmentSubmissionRequest request
    ) {
        AssessmentSubmissionResponse response = assessmentIntakeService.accept(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
