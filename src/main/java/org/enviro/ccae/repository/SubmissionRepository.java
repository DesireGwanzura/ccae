package org.enviro.ccae.repository;

import java.util.Optional;
import java.util.UUID;
import org.enviro.ccae.submissions.domain.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    Optional<Submission> findByConsumerSystemAndIdempotencyKey(
        String consumerSystem,
        String idempotencyKey
    );

    Optional<Submission> findByConsumerSystemAndConsumerSubmissionReference(
        String consumerSystem,
        String consumerSubmissionReference
    );

    boolean existsByConsumerSystemAndIdempotencyKey(
        String consumerSystem,
        String idempotencyKey
    );
}
