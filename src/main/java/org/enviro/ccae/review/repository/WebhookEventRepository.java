package org.enviro.ccae.review.repository;

import org.enviro.ccae.review.domain.EventStatus;
import org.enviro.ccae.review.domain.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {
    List<WebhookEvent> findByStatus(EventStatus status);
}
