package org.enviro.ccae.assessment.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ScoringCalculatorService {

    public BigDecimal calculateFinalScore(int totalTests, int passedTests, boolean protectedPassed, BigDecimal qualityScore) {
        if (totalTests == 0) {
            return BigDecimal.ZERO;
        }

        // Test suite percentage (70% weight)
        BigDecimal testRatio = BigDecimal.valueOf(passedTests)
                .divide(BigDecimal.valueOf(totalTests), 4, RoundingMode.HALF_UP);
        BigDecimal testScore = testRatio.multiply(BigDecimal.valueOf(70));

        // Quality analysis score (30% weight)
        BigDecimal weightedQualityScore = qualityScore.multiply(BigDecimal.valueOf(0.30));

        BigDecimal rawScore = testScore.add(weightedQualityScore);

        // Apply protected tests penalty if hidden suites failed
        if (!protectedPassed) {
            rawScore = rawScore.multiply(BigDecimal.valueOf(0.80)); // 20% penalty
        }

        return rawScore.setScale(2, RoundingMode.HALF_UP);
    }
}
