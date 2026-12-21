package ro.tpjad.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ro.tpjad.auth.entity.Role;

// New account details, submitted by a teacher
public record UserRequest(

        @NotBlank(message = "Username is required")
        @Pattern(regexp = "[A-Za-z0-9._-]{3,80}",
                message = "Use 3 to 80 letters, digits, dots, underscores or hyphens")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Use 8 to 72 characters for the password")
        String password,

        @NotBlank(message = "Full name is required")
        @Size(max = 160, message = "Full name must be at most 160 characters")
        String fullName,

        @NotNull(message = "Role is required")
        Role role,

        @Positive(message = "Student id must be positive")
        Long studentId
) {
}
