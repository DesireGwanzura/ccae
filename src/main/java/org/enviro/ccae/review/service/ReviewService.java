package org.enviro.ccae.review.service;

import org.enviro.ccae.reporting.domain.AssessmentReport;
import org.enviro.ccae.reporting.service.ReportingService;
import org.enviro.ccae.review.domain.ReviewDecision;
import org.enviro.ccae.review.exception.ReviewNotFoundException;
import org.enviro.ccae.review.repository.ReviewDecisionRepository;
import org.enviro.ccae.review.web.dto.SubmitReviewRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {

    private final ReviewDecisionRepository reviewRepository;
    private final ReportingService reportingService;
    private final WebhookNotificationService webhookService;

    public ReviewService(ReviewDecisionRepository reviewRepository,
                         ReportingService reportingService,
                         WebhookNotificationService webhookService) {
        this.reviewRepository = reviewRepository;
        this.reportingService = reportingService;
        this.webhookService = webhookService;
    }

    public ReviewDecision submitReview(SubmitReviewRequest request) {
        AssessmentReport report = reportingService.getReport(request.reportId());

        ReviewDecision decision = new ReviewDecision(
                report.getId(),
                request.reviewerEmail(),
                request.decision(),
                request.overrideScore(),
                request.comments()
        );

        ReviewDecision saved = reviewRepository.save(decision);

        // Dispatch integration webhook event
        String payload = String.format("{\"reportRef\":\"%s\",\"decision\":\"%s\",\"reviewer\":\"%s\"}",
                report.getReportReference(), request.decision(), request.reviewerEmail());
        webhookService.dispatchNotification("CANDIDATE_REVIEW_COMPLETED", payload);

        return saved;
    }

    @Transactional(readOnly = true)
    public ReviewDecision getReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ReviewNotFoundException("Review decision not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public ReviewDecision getReviewByReport(Long reportId) {
        return reviewRepository.findByReportId(reportId)
                .orElseThrow(() -> new ReviewNotFoundException("Review decision not found for report id: " + reportId));
    }
}
