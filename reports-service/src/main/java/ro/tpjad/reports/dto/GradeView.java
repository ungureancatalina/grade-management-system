package ro.tpjad.reports.dto;

import java.time.LocalDate;

// Local copy of the grade payload published by grades-service.
// Duplicated on purpose instead of sharing a module, so the two services stay
// independent. Keep the field names identical to GradeResponse on the other side.
public record GradeView(
        Long id,
        Long studentId,
        String studentName,
        Long subjectId,
        String subjectName,
        String subjectCode,
        Integer credits,
        Integer value,
        LocalDate examDate,
        String observations,
        boolean passing
) {
}
