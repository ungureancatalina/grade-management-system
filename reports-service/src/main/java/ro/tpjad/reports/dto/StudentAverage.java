package ro.tpjad.reports.dto;

import java.math.BigDecimal;

// The personal report contains only the student's own position in the ranking
public record StudentAverage(
        Long studentId,
        BigDecimal simpleAverage,
        BigDecimal weightedAverage,
        Integer position,
        int gradeCount,
        int passingCount,
        long earnedCredits,
        long totalCredits,
        BigDecimal passRate
) {
}
