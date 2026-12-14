package ro.tpjad.grades.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

/**
 * Representation of a grade returned by the REST API.
 *
 * <p>The student and subject names are flattened into the payload so that the
 * user interface and the reports service can render a row without issuing a
 * second request.</p>
 *
 * @param id           database identifier
 * @param studentId    identifier of the graded student
 * @param studentName  full name of the student
 * @param subjectId    identifier of the subject
 * @param subjectName  name of the subject
 * @param subjectCode  short code of the subject
 * @param credits      credits of the subject, needed for weighted averages
 * @param value        the mark
 * @param examDate     day of the exam
 * @param observations optional note
 * @param passing      whether the mark is 5 or higher
 */
public record GradeResponse(
        Long id,
        Long studentId,
        String studentName,
        Long subjectId,
        String subjectName,
        String subjectCode,
        Integer credits,
        Integer value,
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate examDate,
        String observations,
        boolean passing
) {
}
