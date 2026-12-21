package ro.tpjad.reports.dto;

import java.math.BigDecimal;

// One student in the ranking, ordered by weighted average
public record RankingEntry(
        int position,
        Long studentId,
        String studentName,
        int gradeCount,
        BigDecimal simpleAverage,
        BigDecimal weightedAverage,
        long earnedCredits
) {
}
