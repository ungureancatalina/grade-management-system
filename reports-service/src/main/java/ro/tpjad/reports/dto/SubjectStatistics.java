package ro.tpjad.reports.dto;

import java.math.BigDecimal;

// Marks and pass rate for one subject
public record SubjectStatistics(
        Long subjectId,
        int gradeCount,
        BigDecimal average,
        Integer highest,
        Integer lowest,
        BigDecimal passRate
) {
}
