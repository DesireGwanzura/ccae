package org.enviro.ccae.review.web;

import org.enviro.ccae.review.domain.ReviewDecision;
import org.enviro.ccae.review.service.ReviewService;
import org.enviro.ccae.review.web.dto.ReviewDecisionResponse;
import org.enviro.ccae.review.web.dto.SubmitReviewRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDecisionResponse submitReview(@RequestBody SubmitReviewRequest request) {
        ReviewDecision decision = service.submitReview(request);
        return ReviewDecisionResponse.fromEntity(decision);
    }

    @GetMapping("/{id}")
    public ReviewDecisionResponse getReview(@PathVariable Long id) {
        return ReviewDecisionResponse.fromEntity(service.getReview(id));
    }

    @GetMapping("/report/{reportId}")
    public ReviewDecisionResponse getReviewByReport(@PathVariable Long reportId) {
        return ReviewDecisionResponse.fromEntity(service.getReviewByReport(reportId));
    }
}
