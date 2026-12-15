package org.enviro.ccae.review.service;

import org.enviro.ccae.review.domain.EventStatus;
import org.enviro.ccae.review.domain.WebhookEvent;
import org.enviro.ccae.review.repository.WebhookEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WebhookNotificationService {

    private final WebhookEventRepository webhookEventRepository;

    public WebhookNotificationService(WebhookEventRepository webhookEventRepository) {
        this.webhookEventRepository = webhookEventRepository;
    }

    public WebhookEvent dispatchNotification(String eventType, String payloadJson) {
        WebhookEvent event = new WebhookEvent(eventType, payloadJson);
        event.setStatus(EventStatus.SENT); // Mock instant dispatch for integration engine
        return webhookEventRepository.save(event);
    }
}
