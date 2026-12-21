package ro.tpjad.reports.dto;

import java.math.BigDecimal;

// The overview counts only students and subjects with at least one mark
public record OverallReport(
        int gradedStudents,
        int totalGrades,
        long subjectsCovered,
        BigDecimal simpleAverage,
        BigDecimal weightedAverage,
        BigDecimal passRate,
        RankingEntry topStudent
) {
}
