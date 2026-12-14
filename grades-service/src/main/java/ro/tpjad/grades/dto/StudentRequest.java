package ro.tpjad.grades.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Payload accepted when creating or updating a student
public record StudentRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 80, message = "First name must be at most 80 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 80, message = "Last name must be at most 80 characters")
        String lastName,

        @NotBlank(message = "E-mail is required")
        @Email(message = "E-mail must be a valid address")
        @Size(max = 160, message = "E-mail must be at most 160 characters")
        String email,

        @NotBlank(message = "Registration number is required")
        @Size(max = 20, message = "Registration number must be at most 20 characters")
        String registrationNumber,

        @NotNull(message = "Study year is required")
        @Min(value = 1, message = "Study year must be at least 1")
        @Max(value = 6, message = "Study year must be at most 6")
        Integer studyYear
) {
}
