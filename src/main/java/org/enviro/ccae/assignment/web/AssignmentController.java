package org.enviro.ccae.assignment.web;

import org.enviro.ccae.assignment.domain.Assignment;
import org.enviro.ccae.assignment.service.AssignmentService;
import org.enviro.ccae.assignment.web.dto.AssignmentResponse;
import org.enviro.ccae.assignment.web.dto.CreateAssignmentRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assignments")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse createAssignment(@RequestBody CreateAssignmentRequest request) {
        Assignment created = service.createAssignment(request);
        return AssignmentResponse.fromEntity(created);
    }

    @GetMapping("/{id}")
    public AssignmentResponse getAssignment(@PathVariable Long id) {
        return AssignmentResponse.fromEntity(service.getAssignment(id));
    }

    @GetMapping
    public List<AssignmentResponse> getAllAssignments() {
        return service.getAllAssignments().stream()
                .map(AssignmentResponse::fromEntity)
                .toList();
    }

    @PostMapping("/{id}/publish")
    public AssignmentResponse publishAssignment(@PathVariable Long id) {
        return AssignmentResponse.fromEntity(service.publishAssignment(id));
    }
}
