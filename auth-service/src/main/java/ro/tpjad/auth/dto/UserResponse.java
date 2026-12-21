package ro.tpjad.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;

import java.time.Instant;

// Only the login response includes a token
public record UserResponse(
        Long id,
        String username,
        String displayName,
        Role role,
        Long studentId,
        @JsonInclude(JsonInclude.Include.NON_NULL) String token,
        @JsonInclude(JsonInclude.Include.NON_NULL) Instant expiresAt
) {
    public static UserResponse of(User user, String token, Instant expiresAt) {
        return new UserResponse(user.getId(), user.getUsername(), user.getFullName(),
                user.getRole(), user.getStudentId(), token, expiresAt);
    }
}
