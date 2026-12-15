package org.enviro.ccae.assignment.service;

import org.enviro.ccae.assignment.domain.Assignment;
import org.enviro.ccae.assignment.domain.AssignmentStatus;
import org.enviro.ccae.assignment.domain.RubricItem;
import org.enviro.ccae.assignment.exception.AssignmentNotFoundException;
import org.enviro.ccae.assignment.repository.AssignmentRepository;
import org.enviro.ccae.assignment.web.dto.CreateAssignmentRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AssignmentService {

    private final AssignmentRepository repository;

    public AssignmentService(AssignmentRepository repository) {
        this.repository = repository;
    }

    public Assignment createAssignment(CreateAssignmentRequest request) {
        Assignment assignment = new Assignment(request.title(), request.description());

        if (request.rubric() != null) {
            request.rubric().forEach(r ->
                    assignment.addRubricItem(new RubricItem(r.category(), r.criterion(), r.maxScore(), r.weight()))
            );
        }

        return repository.save(assignment);
    }

    @Transactional(readOnly = true)
    public Assignment getAssignment(Long id) {
        return repository.findById(id).orElseThrow(() -> new AssignmentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Assignment> getAllAssignments() {
        return repository.findAll();
    }

    public Assignment publishAssignment(Long id) {
        Assignment assignment = getAssignment(id);
        assignment.setStatus(AssignmentStatus.PUBLISHED);
        return repository.save(assignment);
    }
}
