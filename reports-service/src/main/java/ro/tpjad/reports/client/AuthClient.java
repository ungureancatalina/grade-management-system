package ro.tpjad.reports.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

// auth-service checks the signature, expiry, account and logout for each request
@Component
public class AuthClient {

    private final RestClient client;

    public AuthClient(RestClient authServiceClient) {
        this.client = authServiceClient;
    }

    // Class reports never go to students
    public void requireTeacher(String authorization) {
        requireTeacherOrOwner(authorization, null);
    }

    // The only exception is a student's own average
    public void requireTeacherOrOwner(String authorization, Long studentId) {
        CurrentUser user = currentUser(authorization);
        boolean owner = studentId != null && studentId.equals(user.studentId()) && "STUDENT".equals(user.role());
        if (!"TEACHER".equals(user.role()) && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this report");
        }
    }

    // Forward the token unchanged. No signing key is needed here.
    private CurrentUser currentUser(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A login token is required");
        }

        CurrentUser user;
        try {
            user = client.get().uri("/api/auth/me")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve().body(CurrentUser.class);
        } catch (HttpClientErrorException.Unauthorized exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired login token");
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The authentication service is unavailable. Please try again later.");
        }

        if (user == null || user.role() == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The authentication service did not return a user.");
        }
        return user;
    }

    // Only the fields needed for the access check
    private record CurrentUser(String role, Long studentId) {
    }
}
