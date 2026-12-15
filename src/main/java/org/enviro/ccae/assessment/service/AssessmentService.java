package org.enviro.ccae.assessment.service;

import org.enviro.ccae.assessment.domain.AssessmentResult;
import org.enviro.ccae.assessment.domain.RubricScore;
import org.enviro.ccae.assessment.exception.AssessmentNotFoundException;
import org.enviro.ccae.assessment.repository.AssessmentResultRepository;
import org.enviro.ccae.assessment.web.dto.EvaluateSubmissionRequest;
import org.enviro.ccae.execution.service.ExecutionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class AssessmentService {

    private final AssessmentResultRepository repository;
    private final ExecutionService executionService;
    private final ScoringCalculatorService scoringCalculator;

    public AssessmentService(AssessmentResultRepository repository,
                             ExecutionService executionService,
                             ScoringCalculatorService scoringCalculator) {
        this.repository = repository;
        this.executionService = executionService;
        this.scoringCalculator = scoringCalculator;
    }

    public AssessmentResult evaluateExecution(EvaluateSubmissionRequest request) {
        // 1. Verify execution job exists
        executionService.getExecutionJob(request.executionJobId());

        // 2. Compute final deterministic score
        BigDecimal finalScore = scoringCalculator.calculateFinalScore(
                request.totalTests(),
                request.passedTests(),
                request.protectedTestsPassed(),
                request.qualityScore()
        );

        String feedback = String.format("Passed %d/%d tests. Protected suite status: %s. Final Score: %s%%",
                request.passedTests(),
                request.totalTests(),
                request.protectedTestsPassed() ? "PASSED" : "FAILED",
                finalScore);

        AssessmentResult result = new AssessmentResult(
                request.executionJobId(),
                request.totalTests(),
                request.passedTests(),
                request.failedTests(),
                request.skippedTests(),
                request.protectedTestsPassed(),
                request.qualityScore(),
                finalScore,
                feedback
        );

        if (request.rubricScores() != null) {
            request.rubricScores().forEach(s ->
                    result.addRubricScore(new RubricScore(s.rubricItemId(), s.scoreAwarded(), s.notes()))
            );
        }

        return repository.save(result);
    }

    @Transactional(readOnly = true)
    public AssessmentResult getAssessment(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AssessmentNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public AssessmentResult getAssessmentByExecutionJob(Long executionJobId) {
        return repository.findByExecutionJobId(executionJobId)
                .orElseThrow(() -> new AssessmentNotFoundException(executionJobId));
    }
}
