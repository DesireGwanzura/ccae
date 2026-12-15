package org.enviro.ccae.assignment.repository;

import org.enviro.ccae.assignment.domain.Assignment;
import org.enviro.ccae.assignment.domain.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByStatus(AssignmentStatus status);
}
