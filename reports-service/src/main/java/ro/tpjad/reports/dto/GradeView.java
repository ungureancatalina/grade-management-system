package ro.tpjad.reports.dto;

import java.time.LocalDate;

/**
 * Local copy of the grade payload published by grades-service.
 *
 * <p>Duplicating the record instead of sharing a module is deliberate: the two
 * services stay independently deployable and only the JSON contract ties them
 * together. Keep the field names identical to
 * {@code ro.tpjad.grades.dto.GradeResponse}.</p>
 *
 * @param id          identifier of the grade
 * @param studentId   identifier of the graded student
 * @param studentName full name of the student
 * @param subjectId   identifier of the subject
 * @param subjectName name of the subject
 * @param subjectCode short code of the subject
 * @param credits     credits of the subject, for weighted averages
 * @param value       the mark
 * @param examDate    day of the exam
 * @param observations optional note
 * @param passing     whether the mark is 5 or higher
 */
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
