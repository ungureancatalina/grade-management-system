package ro.tpjad.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Credentials supplied by the login form
public record LoginRequest(

        @NotBlank(message = "Username is required")
        @Size(max = 80, message = "Username must be at most 80 characters")
        String username,

        @NotBlank(message = "Password is required")
        String password
) {
}
