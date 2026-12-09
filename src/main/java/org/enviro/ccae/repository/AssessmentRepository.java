package org.enviro.ccae.repository;

import java.util.List;
import java.util.UUID;
import org.enviro.ccae.assessments.domain.Assessment;
import org.enviro.ccae.assessments.domain.AssessmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {
    List<Assessment> findAllByStatus(AssessmentStatus status);

    List<Assessment> findAllByConsumerSystemAndExternalAssignmentReference(
        String consumerSystem,
        String externalAssignmentReference
    );
}
