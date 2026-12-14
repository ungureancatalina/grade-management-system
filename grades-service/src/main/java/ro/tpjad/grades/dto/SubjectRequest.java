package ro.tpjad.grades.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload accepted when creating or updating a subject.
 *
 * @param code     unique short code
 * @param name     full name of the subject
 * @param teacher  teacher holding the course
 * @param credits  number of credits, 1 to 30
 * @param semester semester, 1 or 2
 */
public record SubjectRequest(

        @NotBlank(message = "Code is required")
        @Size(max = 20, message = "Code must be at most 20 characters")
        String code,

        @NotBlank(message = "Name is required")
        @Size(max = 160, message = "Name must be at most 160 characters")
        String name,

        @NotBlank(message = "Teacher is required")
        @Size(max = 160, message = "Teacher must be at most 160 characters")
        String teacher,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
        @Max(value = 30, message = "Credits must be at most 30")
        Integer credits,

        @NotNull(message = "Semester is required")
        @Min(value = 1, message = "Semester must be 1 or 2")
        @Max(value = 2, message = "Semester must be 1 or 2")
        Integer semester
) {
}
