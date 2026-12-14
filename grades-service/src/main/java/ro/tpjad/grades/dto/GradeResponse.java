package ro.tpjad.grades.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

// Representation of a grade returned by the REST API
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
