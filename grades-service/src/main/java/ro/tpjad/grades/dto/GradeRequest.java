package ro.tpjad.grades.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Payload accepted when awarding or editing a grade.
 *
 * @param studentId    identifier of an existing student
 * @param subjectId    identifier of an existing subject
 * @param value        mark between 1 and 10
 * @param examDate     day of the exam, today or earlier
 * @param observations optional note
 */
public record GradeRequest(

        @NotNull(message = "Student is required")
        Long studentId,

        @NotNull(message = "Subject is required")
        Long subjectId,

        @NotNull(message = "Grade value is required")
        @Min(value = 1, message = "Grade must be at least 1")
        @Max(value = 10, message = "Grade must be at most 10")
        Integer value,

        @NotNull(message = "Exam date is required")
        @PastOrPresent(message = "Exam date cannot be in the future")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate examDate,

        @Size(max = 255, message = "Observations must be at most 255 characters")
        String observations
) {
}
